package uk.gov.esos.api.workflow.bpmn.flowable.handler.accountorganisationupdate;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service.OrganisationAccountUpdateSendRejectionEmailService;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateSendRejectionEmailHandlerFlowableTest {

    @InjectMocks
    private OrganisationAccountUpdateSendRejectionEmailHandlerFlowable handler;

    @Mock
    private OrganisationAccountUpdateSendRejectionEmailService sendEmailService;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute() {
        final String requestId = "ACU00015-1";

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID)).thenReturn(requestId);

        handler.execute(execution);

        verify(sendEmailService, times(1)).sendEmail(requestId);
    }
}
