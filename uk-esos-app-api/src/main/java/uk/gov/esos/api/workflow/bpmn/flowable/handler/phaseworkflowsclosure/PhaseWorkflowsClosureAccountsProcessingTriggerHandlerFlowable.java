package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service.PhaseWorkflowsClosureAccountProcessingCreateRequestService;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureAccountsProcessingTriggerHandlerFlowable implements JavaDelegate {

	private final PhaseWorkflowsClosureAccountProcessingCreateRequestService phaseWorkflowsClosureAccountProcessingCreateRequestService;
	
	@Override
    public void execute(DelegateExecution execution) {
		final Long accountId = (Long) execution.getVariable(BpmnProcessConstants.ACCOUNT_ID);
        final String requestId = (String) execution.getVariable(BpmnProcessConstants.REQUEST_ID);
        final String requestBusinessKey = (String) execution.getVariable(BpmnProcessConstants.BUSINESS_KEY);

        // Create request
        phaseWorkflowsClosureAccountProcessingCreateRequestService.createRequest(accountId, requestId, requestBusinessKey);
    }
}
