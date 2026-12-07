package uk.gov.esos.api.workflow.bpmn.flowable.handler.organisationinstallationopening;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationopening.review.service.OrganisationAccountOpeningActivateAccountService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountOpeningActivateAccountHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountOpeningActivateAccountService organisationAccountOpeningActivateAccountService;

    @Override
    public void execute(DelegateExecution execution) {
        organisationAccountOpeningActivateAccountService.execute((String) execution.getVariable(BpmnProcessConstants.REQUEST_ID));
    }
}
