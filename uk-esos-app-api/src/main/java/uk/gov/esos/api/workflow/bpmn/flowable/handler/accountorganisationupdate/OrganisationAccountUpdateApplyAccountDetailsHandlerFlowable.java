package uk.gov.esos.api.workflow.bpmn.flowable.handler.accountorganisationupdate;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service.OrganisationAccountUpdateApplyAccountDetailsService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateApplyAccountDetailsHandlerFlowable implements JavaDelegate {

    private final OrganisationAccountUpdateApplyAccountDetailsService applyAccountDetailsService;

    @Override
    public void execute(DelegateExecution execution) {
        String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
        applyAccountDetailsService.applyAccountDetails(requestId);
    }
}
