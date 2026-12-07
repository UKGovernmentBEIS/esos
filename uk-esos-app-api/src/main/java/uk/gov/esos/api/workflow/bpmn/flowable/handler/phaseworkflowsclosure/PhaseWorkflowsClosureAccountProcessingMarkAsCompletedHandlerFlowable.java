package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service.PhaseWorkflowsClosureAccountProcessingService;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureAccountProcessingMarkAsCompletedHandlerFlowable  implements JavaDelegate {
	
	private final PhaseWorkflowsClosureAccountProcessingService phaseWorkflowsClosureAccountProcessingService;
	
	@Override
    public void execute(DelegateExecution execution) {
		final String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
		final PhaseWorkflowsClosureAccountState accountState = (PhaseWorkflowsClosureAccountState) execution.getVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE);
		
		phaseWorkflowsClosureAccountProcessingService.markAsCompleted(requestId, accountState);
		
		// Close child request if processing failed
		if(!accountState.getErrors().isEmpty()) {
            execution.setVariable(BpmnProcessConstants.REQUEST_DELETE_UPON_TERMINATE, true);
        }		
	}
}
