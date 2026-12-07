package uk.gov.esos.api.workflow.bpmn.flowable.handler.organisationinstallationopening;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationopening.review.service.OrganisationAccountOpeningRejectAccountService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountOpeningRejectAccountHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountOpeningRejectAccountService rejectAccountService;

    @Override
    public void execute(DelegateExecution execution) {
        rejectAccountService.execute((String) execution.getVariable(BpmnProcessConstants.REQUEST_ID));
    }
}
