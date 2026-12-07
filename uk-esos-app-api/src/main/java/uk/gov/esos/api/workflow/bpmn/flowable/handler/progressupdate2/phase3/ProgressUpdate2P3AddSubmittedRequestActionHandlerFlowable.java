package uk.gov.esos.api.workflow.bpmn.flowable.handler.progressupdate2.phase3;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase3.submit.service.ProgressUpdate2P3AddSubmittedRequestActionService;

@Service
@RequiredArgsConstructor
public class ProgressUpdate2P3AddSubmittedRequestActionHandlerFlowable implements JavaDelegate {

    private final ProgressUpdate2P3AddSubmittedRequestActionService addSubmittedRequestActionService;

    @Override
    public void execute(DelegateExecution execution) {
        String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
        addSubmittedRequestActionService.addRequestAction(requestId);
    }
}
