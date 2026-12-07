package uk.gov.esos.api.workflow.bpmn.flowable.handler.accountorganisationupdate;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service.OrganisationAccountUpdateDecisionSubmittedAddRequestActionService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateAddRejectedRequestActionHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountUpdateDecisionSubmittedAddRequestActionService addRequestActionService;

    @Override
    public void execute(DelegateExecution execution) {
        String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
        addRequestActionService.addRequestAction(requestId);
    }
}
