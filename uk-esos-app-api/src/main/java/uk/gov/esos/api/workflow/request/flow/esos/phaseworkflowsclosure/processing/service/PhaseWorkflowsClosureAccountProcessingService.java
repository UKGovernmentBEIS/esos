package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.bpmn.exception.BpmnExecutionException;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.service.TerminateWorkflowsService;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.domain.PhaseWorkflowsClosureAccountProcessingRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;

@Log4j2
@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureAccountProcessingService {

	private final RequestService requestService;
	private final TerminateWorkflowsService terminateWorkflowsService;
	
	@Transactional(rollbackFor = BpmnExecutionException.class, propagation = Propagation.REQUIRES_NEW)
    public void doProcess(Long accountId, PhaseWorkflowsClosureAccountState accountState) throws Exception {
        try {            
            terminateWorkflowsService.closeWorkflowsByAccountIdAndPhaseIn(accountId, Set.of(Phase.PHASE_3));
            
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new BpmnExecutionException(e.getMessage(), List.of(e.getMessage()));
        }
    }

	@Transactional
	public void markAsCompleted(String requestId, PhaseWorkflowsClosureAccountState accountState) {
		final Request request = requestService.findRequestById(requestId);
		final PhaseWorkflowsClosureAccountProcessingRequestMetadata metadata = 
				(PhaseWorkflowsClosureAccountProcessingRequestMetadata) request.getMetadata();
		
		final Request parentRequest = requestService.findRequestById(metadata.getParentRequestId());
		PhaseWorkflowsClosureRequestMetadata parentMetadata =
                (PhaseWorkflowsClosureRequestMetadata) parentRequest.getMetadata();
        accountState.setSucceeded(accountState.getErrors().isEmpty());
        parentMetadata.getAccountStates().put(request.getAccountId(), accountState);
	}
}
