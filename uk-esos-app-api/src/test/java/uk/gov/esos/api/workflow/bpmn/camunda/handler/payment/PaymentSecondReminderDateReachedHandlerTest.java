package uk.gov.esos.api.workflow.bpmn.camunda.handler.payment;

import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.payment.service.PaymentSendReminderNotificationService;

@ExtendWith(MockitoExtension.class)
public class PaymentSecondReminderDateReachedHandlerTest {

    @InjectMocks
    private PaymentSecondReminderDateReachedHandler handler;
    
    @Mock
    private PaymentSendReminderNotificationService paymentSendReminderNotificationService;
    
    @Test
    void execute() {
        final DelegateExecution execution = spy(DelegateExecution.class);
        final String requestId = "1";
        final Date expirationDate = new Date();
        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID)).thenReturn(requestId);
        when(execution.getVariable(BpmnProcessConstants.PAYMENT_EXPIRATION_DATE)).thenReturn(expirationDate);
        
        handler.execute(execution);
        
        verify(execution, times(1)).getVariable(BpmnProcessConstants.REQUEST_ID);
        verify(execution, times(1)).getVariable(BpmnProcessConstants.PAYMENT_EXPIRATION_DATE);
        verify(paymentSendReminderNotificationService, times(1)).sendSecondReminderNotification(requestId, expirationDate);
    }
}