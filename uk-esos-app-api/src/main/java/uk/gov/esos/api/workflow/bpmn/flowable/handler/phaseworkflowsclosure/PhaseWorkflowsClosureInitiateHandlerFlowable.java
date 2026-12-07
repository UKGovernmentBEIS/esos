package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service.PhaseWorkflowsClosureInitiateService;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureInitiateHandlerFlowable implements JavaDelegate {

	private final PhaseWorkflowsClosureInitiateService phaseWorkflowsClosureInitiateService;

	@Override
    public void execute(DelegateExecution execution) {
    	boolean canBeInitiated = phaseWorkflowsClosureInitiateService.isValidDate();
        execution.setVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_INITIATE_FLAG, canBeInitiated);
    }
}
