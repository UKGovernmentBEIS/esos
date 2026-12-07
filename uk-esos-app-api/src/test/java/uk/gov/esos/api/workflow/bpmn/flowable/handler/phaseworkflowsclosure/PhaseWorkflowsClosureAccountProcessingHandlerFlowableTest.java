package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service.PhaseWorkflowsClosureAccountProcessingService;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureAccountProcessingHandlerFlowableTest {

    @InjectMocks
    private PhaseWorkflowsClosureAccountProcessingHandlerFlowable handler;

    @Mock
    private RequestService requestService;

    @Mock
    private PhaseWorkflowsClosureAccountProcessingService phaseWorkflowsClosureAccountProcessingService;

    @Mock
    private DelegateExecution execution;

    @Mock
    private Request request;

    @Test
    void execute() throws Exception {
        final Long accountId = 1L;
        final String requestId = "requestId";

        final PhaseWorkflowsClosureAccountState accountState =
                PhaseWorkflowsClosureAccountState.builder().build();

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID))
                .thenReturn(requestId);
        when(execution.getVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE))
                .thenReturn(accountState);

        when(requestService.findRequestById(requestId)).thenReturn(request);
        when(request.getAccountId()).thenReturn(accountId);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(requestService).findRequestById(requestId);
        verify(phaseWorkflowsClosureAccountProcessingService).doProcess(accountId, accountState);
        verify(requestService).addActionToRequest(request, null, RequestActionType.PHASE_3_WORKFLOWS_CLOSURE, null);
        assertThat(accountState.getErrors()).isEmpty();
        verify(execution).getVariable(BpmnProcessConstants.REQUEST_ID);
        verify(execution).getVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE);
    }

    @Test
    void execute_with_errors() throws Exception {
        final Long accountId = 1L;
        final String requestId = "requestId";
        final String errorMessage = "Processing failed";

        final PhaseWorkflowsClosureAccountState accountState =
                PhaseWorkflowsClosureAccountState.builder().build();

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID))
                .thenReturn(requestId);
        when(execution.getVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE))
                .thenReturn(accountState);
        when(requestService.findRequestById(requestId)).thenReturn(request);
        when(request.getAccountId()).thenReturn(accountId);

        doThrow(new Exception(errorMessage))
                .when(phaseWorkflowsClosureAccountProcessingService)
                .doProcess(accountId, accountState);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(requestService).findRequestById(requestId);
        verify(phaseWorkflowsClosureAccountProcessingService).doProcess(accountId, accountState);
        verify(requestService, never()).addActionToRequest(any(), any(), any(), any());
        assertThat(accountState.getErrors()).containsExactly(errorMessage);
    }
}
