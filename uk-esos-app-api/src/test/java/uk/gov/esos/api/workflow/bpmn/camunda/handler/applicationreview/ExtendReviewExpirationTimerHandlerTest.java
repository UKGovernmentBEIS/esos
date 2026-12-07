package uk.gov.esos.api.workflow.bpmn.camunda.handler.applicationreview;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestExpirationType;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.service.ExtendExpirationTimerService;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestExpirationVarsBuilder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExtendReviewExpirationTimerHandlerTest {

    @InjectMocks
    private ExtendReviewExpirationTimerHandler handler;

    @Mock
    private ExtendExpirationTimerService extendReviewExpirationTimerService;

    @Mock
    private RequestExpirationVarsBuilder requestExpirationVarsBuilder;
    
    @Test
    void execute() {
        final DelegateExecution delegateExecution = mock(DelegateExecution.class);
        String requestId = "1";
        final LocalDate dueDateLocal = LocalDate.of(2023, 1, 2);
        final Date dueDate = Date.from(dueDateLocal
              .atTime(LocalTime.MIN)
              .atZone(ZoneId.systemDefault())
              .toInstant());
        
        final Map<String, Object> vars = Map.of(
                "var1", "val1"
                );
        
        when(delegateExecution.getVariable(BpmnProcessConstants.REQUEST_ID)).thenReturn(requestId);
        when(extendReviewExpirationTimerService.extendTimer(requestId, RequestExpirationType.APPLICATION_REVIEW))
            .thenReturn(dueDateLocal);
        when(requestExpirationVarsBuilder.buildExpirationVars(RequestExpirationType.APPLICATION_REVIEW, dueDate))
            .thenReturn(vars);
        
        handler.execute(delegateExecution);
        
        verify(requestExpirationVarsBuilder, times(1)).buildExpirationVars(RequestExpirationType.APPLICATION_REVIEW, dueDate);
        verify(delegateExecution, times(1)).setVariables(vars);
    }

}
