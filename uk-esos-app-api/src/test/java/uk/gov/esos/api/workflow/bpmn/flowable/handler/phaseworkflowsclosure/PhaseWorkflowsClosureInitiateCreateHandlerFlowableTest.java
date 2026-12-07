package uk.gov.esos.api.workflow.bpmn.flowable.handler.phaseworkflowsclosure;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service.PhaseWorkflowsClosureInitiateService;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureInitiateCreateHandlerFlowableTest {

    @InjectMocks
    private PhaseWorkflowsClosureInitiateCreateHandlerFlowable handler;

    @Mock
    private PhaseWorkflowsClosureInitiateService phaseWorkflowsClosureInitiateService;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute() {
        // Invoke
        handler.execute(execution);

        // Verify
        verify(phaseWorkflowsClosureInitiateService, times(1)).createPhaseWorkflowsClosure();
    }
}
