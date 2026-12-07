package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service.PhaseWorkflowsClosureAccountProcessingService;

@Log4j2
@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureAccountProcessingHandlerFlowable implements JavaDelegate {
	
	private final RequestService requestService;
	private final PhaseWorkflowsClosureAccountProcessingService phaseWorkflowsClosureAccountProcessingService;
	
	@Override
	public void execute(DelegateExecution execution) {
		final String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
		final PhaseWorkflowsClosureAccountState accountState = (PhaseWorkflowsClosureAccountState) execution
	            .getVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE);
	
	    try {
	    	final Request request = requestService.findRequestById(requestId);
	    	
	    	phaseWorkflowsClosureAccountProcessingService.doProcess(request.getAccountId(), accountState);
	    	
	    	requestService.addActionToRequest(request, null, RequestActionType.PHASE_3_WORKFLOWS_CLOSURE, null);
	    } catch (Exception e) {
	        log.error(e.getMessage(), e);
	        accountState.getErrors().add(e.getMessage());
	    }
	}
}