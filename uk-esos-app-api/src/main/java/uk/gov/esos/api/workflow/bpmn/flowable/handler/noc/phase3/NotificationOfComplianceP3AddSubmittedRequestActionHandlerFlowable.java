package uk.gov.esos.api.workflow.bpmn.flowable.handler.noc.phase3;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase3.submit.service.NotificationOfComplianceP3AddSubmittedRequestActionService;

@Service
@RequiredArgsConstructor
public class NotificationOfComplianceP3AddSubmittedRequestActionHandlerFlowable implements JavaDelegate {

    private final NotificationOfComplianceP3AddSubmittedRequestActionService addSubmittedRequestActionService;

    @Override
    public void execute(DelegateExecution execution) {
        String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
        addSubmittedRequestActionService.addRequestAction(requestId);
    }
}
