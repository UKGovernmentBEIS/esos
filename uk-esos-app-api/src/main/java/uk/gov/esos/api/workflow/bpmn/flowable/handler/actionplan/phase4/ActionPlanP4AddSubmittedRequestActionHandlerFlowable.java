package uk.gov.esos.api.workflow.bpmn.flowable.handler.actionplan.phase4;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActionPlanP4AddSubmittedRequestActionHandlerFlowable implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        //TODO
    }
}
