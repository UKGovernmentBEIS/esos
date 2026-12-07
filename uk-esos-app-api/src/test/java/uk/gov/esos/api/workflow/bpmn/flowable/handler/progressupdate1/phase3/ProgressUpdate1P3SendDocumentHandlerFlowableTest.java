package uk.gov.esos.api.workflow.bpmn.flowable.handler.progressupdate1.phase3;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ProgressUpdate1P3SendDocumentHandlerFlowableTest {

    @InjectMocks
    private ProgressUpdate1P3SendDocumentHandlerFlowable handler;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute() {
        handler.execute(execution);

        verifyNoInteractions(execution);
    }
}
