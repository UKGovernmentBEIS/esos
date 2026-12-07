package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.service.PhaseWorkflowsClosureService;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureCompletedHandlerFlowable implements JavaDelegate {
		
	private final PhaseWorkflowsClosureService phaseWorkflowsClosureService;
	
	@Override
	public void execute(DelegateExecution execution) {
		final String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
		phaseWorkflowsClosureService.complete(requestId);
	}
}
