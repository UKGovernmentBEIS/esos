package uk.gov.esos.api.workflow.bpmn.flowable.handler.organisationinstallationopening;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationopening.review.service.OrganisationAccountOpeningSendApprovalEmailService;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountOpeningSendApprovalEmailHandlerFlowableTest {

    @InjectMocks
    private OrganisationAccountOpeningSendApprovalEmailHandlerFlowable handler;

    @Mock
    private OrganisationAccountOpeningSendApprovalEmailService sendApprovalEmailService;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute() {
        final String requestId = "REQ-1";

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID)).thenReturn(requestId);

        handler.execute(execution);

        verify(execution, times(1)).getVariable(BpmnProcessConstants.REQUEST_ID);
        verify(sendApprovalEmailService, times(1)).sendEmail(requestId);
    }
}
