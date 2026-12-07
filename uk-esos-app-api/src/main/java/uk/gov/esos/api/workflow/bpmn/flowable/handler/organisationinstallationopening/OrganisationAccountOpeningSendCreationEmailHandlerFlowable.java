package uk.gov.esos.api.workflow.bpmn.flowable.handler.organisationinstallationopening;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationopening.submit.service.OrganisationAccountOpeningSendCreationEmailService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountOpeningSendCreationEmailHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountOpeningSendCreationEmailService sendCreationEmailService;

    @Override
    public void execute(DelegateExecution delegateExecution) {
        String requestId = (String) delegateExecution.getVariable(BpmnProcessConstants.REQUEST_ID);
        sendCreationEmailService.sendEmail(requestId);
    }
}
