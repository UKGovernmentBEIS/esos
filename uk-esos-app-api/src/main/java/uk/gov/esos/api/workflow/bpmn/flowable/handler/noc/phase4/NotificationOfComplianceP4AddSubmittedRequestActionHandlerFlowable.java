package uk.gov.esos.api.workflow.bpmn.flowable.handler.noc.phase4;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationOfComplianceP4AddSubmittedRequestActionHandlerFlowable implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
    	// TODO
    }
}
