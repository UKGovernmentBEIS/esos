package uk.gov.esos.api.workflow.bpmn.flowable.handler.organisationinstallationopening;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationopening.review.service.OrganisationAccountOpeningDecisionSubmittedAddRequestActionService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountOpeningAddRejectedRequestActionHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountOpeningDecisionSubmittedAddRequestActionService addRequestActionService;

    @Override
    public void execute(DelegateExecution delegateExecution) {
        String requestId = (String) delegateExecution.getVariable(BpmnProcessConstants.REQUEST_ID);
        addRequestActionService.addRequestAction(requestId);
    }
}
