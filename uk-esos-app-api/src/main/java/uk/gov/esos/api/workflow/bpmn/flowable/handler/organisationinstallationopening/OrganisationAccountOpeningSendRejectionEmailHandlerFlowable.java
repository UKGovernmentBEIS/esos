package uk.gov.esos.api.workflow.bpmn.flowable.handler.organisationinstallationopening;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationopening.review.service.OrganisationAccountOpeningSendRejectionEmailService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountOpeningSendRejectionEmailHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountOpeningSendRejectionEmailService sendRejectionEmailService;

    @Override
    public void execute(DelegateExecution delegateExecution) {
        String requestId = (String) delegateExecution.getVariable(BpmnProcessConstants.REQUEST_ID);
        sendRejectionEmailService.sendEmail(requestId);
    }
}
