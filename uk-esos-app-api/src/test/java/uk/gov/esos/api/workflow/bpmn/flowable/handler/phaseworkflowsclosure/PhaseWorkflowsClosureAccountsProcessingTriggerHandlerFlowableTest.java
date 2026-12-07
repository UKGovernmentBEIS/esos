package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service.PhaseWorkflowsClosureAccountProcessingCreateRequestService;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureAccountsProcessingTriggerHandlerFlowableTest {

    @InjectMocks
    private PhaseWorkflowsClosureAccountsProcessingTriggerHandlerFlowable handler;

    @Mock
    private PhaseWorkflowsClosureAccountProcessingCreateRequestService phaseWorkflowsClosureAccountProcessingCreateRequestService;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute() {
        final Long accountId = 1L;
        final String requestId = "requestId";
        final String requestBusinessKey = "requestBusinessKey";

        when(execution.getVariable(BpmnProcessConstants.ACCOUNT_ID))
                .thenReturn(accountId);
        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID))
                .thenReturn(requestId);
        when(execution.getVariable(BpmnProcessConstants.BUSINESS_KEY))
                .thenReturn(requestBusinessKey);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(phaseWorkflowsClosureAccountProcessingCreateRequestService, times(1))
                .createRequest(accountId, requestId, requestBusinessKey);
        verify(execution, times(1))
                .getVariable(BpmnProcessConstants.ACCOUNT_ID);
        verify(execution, times(1))
                .getVariable(BpmnProcessConstants.REQUEST_ID);
        verify(execution, times(1))
                .getVariable(BpmnProcessConstants.BUSINESS_KEY);
    }
}
