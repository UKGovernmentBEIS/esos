package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service.PhaseWorkflowsClosureAccountProcessingService;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureAccountProcessingMarkAsCompletedHandlerFlowableTest {

    @InjectMocks
    private PhaseWorkflowsClosureAccountProcessingMarkAsCompletedHandlerFlowable handler;

    @Mock
    private DelegateExecution execution;

    @Mock
    private PhaseWorkflowsClosureAccountProcessingService phaseWorkflowsClosureAccountProcessingService;

    @Test
    void execute_without_errors() {
        final String requestId = "requestId";
        final PhaseWorkflowsClosureAccountState accountState =
                PhaseWorkflowsClosureAccountState.builder()
                        .errors(new ArrayList<>())
                        .build();

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID))
                .thenReturn(requestId);
        when(execution.getVariable(
                BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE))
                .thenReturn(accountState);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(execution).getVariable(BpmnProcessConstants.REQUEST_ID);
        verify(execution).getVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE);
        verify(phaseWorkflowsClosureAccountProcessingService).markAsCompleted(requestId, accountState);
        verify(execution, never()).setVariable(BpmnProcessConstants.REQUEST_DELETE_UPON_TERMINATE, true);
    }

    @Test
    void execute_with_errors() {
        final String requestId = "requestId";
        final PhaseWorkflowsClosureAccountState accountState =
                PhaseWorkflowsClosureAccountState.builder()
                        .errors(new ArrayList<>(List.of("error1", "error2")))
                        .build();

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID))
                .thenReturn(requestId);
        when(execution.getVariable(
                BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE))
                .thenReturn(accountState);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(execution).getVariable(BpmnProcessConstants.REQUEST_ID);
        verify(execution).getVariable(BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE);
        verify(phaseWorkflowsClosureAccountProcessingService).markAsCompleted(requestId, accountState);
        verify(execution).setVariable(BpmnProcessConstants.REQUEST_DELETE_UPON_TERMINATE, true);
    }
}
