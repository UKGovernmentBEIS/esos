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
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.service.PhaseWorkflowsClosureService;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureCompletedHandlerFlowableTest {

    @InjectMocks
    private PhaseWorkflowsClosureCompletedHandlerFlowable handler;

    @Mock
    private PhaseWorkflowsClosureService phaseWorkflowsClosureService;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute() {
        final String requestId = "requestId";

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID))
                .thenReturn(requestId);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(phaseWorkflowsClosureService, times(1)).complete(requestId);
        verify(execution, times(1)).getVariable(BpmnProcessConstants.REQUEST_ID);
    }
}
