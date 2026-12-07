package uk.gov.esos.api.workflow.bpmn.flowable.handler.accountorganisationupdate;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service.OrganisationAccountUpdateSendApprovalEmailService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateSendApprovalEmailHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountUpdateSendApprovalEmailService sendApprovalEmailService;

    @Override
    public void execute(DelegateExecution execution) {
        String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
        sendApprovalEmailService.sendEmail(requestId);
    }
}
