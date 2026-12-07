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
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service.PhaseWorkflowsClosureInitiateService;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureInitiateHandlerFlowableTest {

    @InjectMocks
    private PhaseWorkflowsClosureInitiateHandlerFlowable handler;

    @Mock
    private PhaseWorkflowsClosureInitiateService phaseWorkflowsClosureInitiateService;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute_whenDateIsValid() {
        when(phaseWorkflowsClosureInitiateService.isValidDate()).thenReturn(true);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(phaseWorkflowsClosureInitiateService, times(1)).isValidDate();
        verify(execution, times(1)).setVariable(
                BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_INITIATE_FLAG, true);
    }

    @Test
    void execute_whenDateIsInvalid() {
        when(phaseWorkflowsClosureInitiateService.isValidDate()).thenReturn(false);

        // Invoke
        handler.execute(execution);

        // Verify
        verify(phaseWorkflowsClosureInitiateService, times(1)).isValidDate();
        verify(execution, times(1)).setVariable(
                BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_INITIATE_FLAG, false);
    }
}
