package uk.gov.esos.api.workflow.bpmn.flowable.handler.accountorganisationupdate;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service.OrganisationAccountUpdateQualificationStatusChangeService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdatePostActionsHandlerFlowable implements JavaDelegate {

	private final OrganisationAccountUpdateQualificationStatusChangeService service;
	
    @Override
    public void execute(DelegateExecution execution) {
    	String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
    	service.handleQualificationStatusChanges(requestId);
    }
}
