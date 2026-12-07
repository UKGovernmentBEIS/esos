package uk.gov.esos.api.workflow.bpmn.flowable.handler.accountorganisationupdate;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service.OrganisationAccountUpdateDecisionSubmittedAddRequestActionService;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateAddRejectedRequestActionHandlerFlowableTest {

    @InjectMocks
    private OrganisationAccountUpdateAddRejectedRequestActionHandlerFlowable handler;

    @Mock
    private OrganisationAccountUpdateDecisionSubmittedAddRequestActionService addRequestActionService;

    @Mock
    private DelegateExecution execution;

    @Test
    void execute() {
        final String requestId = "ACU00015-1";

        when(execution.getVariable(BpmnProcessConstants.REQUEST_ID)).thenReturn(requestId);

        handler.execute(execution);

        verify(addRequestActionService, times(1)).addRequestAction(requestId);
    }
}
