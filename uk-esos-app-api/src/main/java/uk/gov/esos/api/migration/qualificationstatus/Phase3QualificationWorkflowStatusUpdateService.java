package uk.gov.esos.api.migration.qualificationstatus;

import java.util.EnumSet;

import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.flow.common.service.TerminateWorkflowsService;

@Service
@RequiredArgsConstructor
@ConditionalOnAvailableEndpoint(endpoint = Phase3QualificationWorkflowStatusMigrationService.class)
public class Phase3QualificationWorkflowStatusUpdateService {

    private final TerminateWorkflowsService terminateWorkflowsService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateWorkflowStatuses(Long accountId) {
        terminateWorkflowsService.terminateWorkflowsByAccountIdAndPhaseIn(accountId, EnumSet.of(Phase.PHASE_3));
    }
}
