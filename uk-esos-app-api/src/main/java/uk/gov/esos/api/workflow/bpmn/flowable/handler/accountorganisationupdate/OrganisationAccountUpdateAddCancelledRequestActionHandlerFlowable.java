package uk.gov.esos.api.workflow.bpmn.flowable.handler.accountorganisationupdate;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service.OrganisationAccountUpdateCancelService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateAddCancelledRequestActionHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountUpdateCancelService cancelService;

    @Override
    public void execute(DelegateExecution execution) {
        String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
        cancelService.addRequestAction(requestId);
    }
}
