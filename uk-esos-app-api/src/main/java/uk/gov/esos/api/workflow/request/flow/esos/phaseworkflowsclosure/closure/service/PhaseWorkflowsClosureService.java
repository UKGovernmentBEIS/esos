package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.config.PhaseWorkflowClosureConfig;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;
import uk.gov.esos.api.workflowperiod.domain.WorkFlowValidPeriod;
import uk.gov.esos.api.workflowperiod.service.WorkFlowValidPeriodService;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureService {

	private final RequestService requestService;
	private final PhaseWorkflowClosureConfig phaseWorkflowsClosureConfig;
	private final WorkFlowValidPeriodService workFlowValidPeriodService;
	
	@Transactional
	public void complete(String requestId) {
		final Request batchRequest = requestService.findRequestById(requestId);
		final PhaseWorkflowsClosureRequestMetadata metadata = (PhaseWorkflowsClosureRequestMetadata) batchRequest.getMetadata();

		// Update dates if later than closure date
		updatePhase3WorkflowDates();
		
		// Update status
        if(metadata.getFailedAccounts() > 0) {
            requestService.updateRequestStatus(requestId, RequestStatus.COMPLETED_WITH_FAILURES);
        }		
	}
	
	private void updatePhase3WorkflowDates() {
		final LocalDateTime triggerDate = phaseWorkflowsClosureConfig.getPhase3TriggerDate().atTime(12, 00);
		final LocalDateTime updatedDate = triggerDate.minusDays(1);

        final List<WorkFlowValidPeriod> periods =
                workFlowValidPeriodService.findByTypes(Set.of(
                		RequestType.ACTION_PLAN_P3,
                		RequestType.PROGRESS_UPDATE_1_P3,
                		RequestType.PROGRESS_UPDATE_2_P3
                ));

        periods.forEach(period -> {
            if (!period.getInitiateStartDate().isBefore(triggerDate)) {
                period.setInitiateStartDate(updatedDate);
            }

            if (!period.getInitiateEndDate().isBefore(triggerDate)) {
                period.setInitiateEndDate(updatedDate);
            }

            if (!period.getSubmitStartDate().isBefore(triggerDate)) {
                period.setSubmitStartDate(updatedDate);
            }

            if (!period.getSubmitEndDate().isBefore(triggerDate)) {
                period.setSubmitEndDate(updatedDate);
            }
        });
    }
}
