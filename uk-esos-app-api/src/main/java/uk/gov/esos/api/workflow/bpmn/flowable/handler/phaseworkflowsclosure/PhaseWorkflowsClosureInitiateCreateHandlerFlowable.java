package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service.PhaseWorkflowsClosureInitiateService;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureInitiateCreateHandlerFlowable implements JavaDelegate {

	private final PhaseWorkflowsClosureInitiateService phaseWorkflowsClosureInitiateService;

	@Override
    public void execute(DelegateExecution execution) {
    	phaseWorkflowsClosureInitiateService.createPhaseWorkflowsClosure();
    }
}
