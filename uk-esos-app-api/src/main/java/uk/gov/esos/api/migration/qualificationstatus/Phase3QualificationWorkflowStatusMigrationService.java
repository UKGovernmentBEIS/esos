package uk.gov.esos.api.migration.qualificationstatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.actuate.endpoint.annotation.Selector;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.boot.actuate.endpoint.web.annotation.WebEndpoint;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.utils.ExceptionUtils;
import uk.gov.esos.api.migration.ExecutionMode;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestRepository;

/**
 * One-off job for the existing accounts that do not qualify for Phase 3:
 * their COMPLETED AP/PU1/PU2 Phase 3 workflows become WITHDRAWN and the IN_PROGRESS ones become DISCONTINUED.
 */
@Component
@WebEndpoint(id = "phase3QualificationWorkflowStatus")
@ConditionalOnAvailableEndpoint(endpoint = Phase3QualificationWorkflowStatusMigrationService.class)
@RequiredArgsConstructor
@Log4j2
public class Phase3QualificationWorkflowStatusMigrationService {

    private static final Set<RequestType> PHASE_3_WORKFLOWS = Set.of(
            RequestType.ACTION_PLAN_P3, RequestType.PROGRESS_UPDATE_1_P3, RequestType.PROGRESS_UPDATE_2_P3);

    private static final Map<RequestStatus, RequestStatus> TARGET_STATUSES = Map.of(
            RequestStatus.COMPLETED, RequestStatus.WITHDRAWN,
            RequestStatus.IN_PROGRESS, RequestStatus.DISCONTINUED);

    private final RequestRepository requestRepository;
    private final Phase3QualificationWorkflowStatusUpdateService phase3QualificationWorkflowStatusUpdateService;

    /**
     * Finds the Phase 3 workflows that do not match the Phase 3 qualification of their account.
     *
     * @param mode READ only reports the mismatches, UPDATE also fixes them (one transaction per account)
     * @return the mismatching workflows per account, the accounts that failed and a summary line
     */
    @WriteOperation
    public List<String> migrate(@Selector ExecutionMode mode) {
        final Map<Long, List<Request>> mismatchesByAccount = requestRepository
                .findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase(PHASE_3_WORKFLOWS, TARGET_STATUSES.keySet(), Phase.PHASE_3)
                .stream()
                .collect(Collectors.groupingBy(Request::getAccountId, LinkedHashMap::new, Collectors.toList()));

        final List<String> results = new ArrayList<>();
        int failed = 0;
        for (Map.Entry<Long, List<Request>> mismatch : mismatchesByAccount.entrySet()) {
            final Long accountId = mismatch.getKey();
            final List<Request> requests = mismatch.getValue();

            if (mode == ExecutionMode.UPDATE) {
                try {
                    phase3QualificationWorkflowStatusUpdateService.updateWorkflowStatuses(accountId);
                    log.info("Phase 3 workflow statuses updated for account {}", accountId);
                } catch (Exception e) {
                    failed++;
                    results.add(String.format("ERROR: account %d not updated (%s): %s", accountId,
                            requests.stream().map(Request::getId).collect(Collectors.joining(", ")),
                            ExceptionUtils.getRootCause(e).getMessage()));
                    log.error("Phase 3 workflow statuses update failed for account {}", accountId, e);
                    continue;
                }
            }

            requests.forEach(request -> results.add(toResult(request)));
        }

        final int found = mismatchesByAccount.size();
        final int fixed = mode == ExecutionMode.UPDATE ? found - failed : 0;
        final String summary = String.format("%s: %d accounts with mismatches found, %d fixed, %d failed", mode, found, fixed, failed);
        results.add(summary);
        log.info("Phase 3 qualification workflow status migration {}", summary);

        return results;
    }

    private String toResult(Request request) {
        return String.format("account %d: %s (%s) %s -> %s", request.getAccountId(), request.getId(), request.getType(),
                request.getStatus(), TARGET_STATUSES.get(request.getStatus()));
    }
}
