package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.handler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestTaskService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.CancelOutcomeConstant;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestTaskActionEmptyPayload;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateApplicationCancelActionHandlerTest {

    @InjectMocks
    private OrganisationAccountUpdateApplicationCancelActionHandler handler;

    @Mock
    private RequestTaskService requestTaskService;

    @Mock
    private WorkflowService workflowService;

    @Test
    void process() {
        Long requestTaskId = 1L;
        String processTaskId = "processTaskId";
        String requestId = "ACU00015-1";

        RequestTask requestTask = RequestTask.builder()
                .request(Request.builder().id(requestId).accountId(15L).build())
                .processTaskId(processTaskId)
                .build();

        AppUser user = AppUser.builder().build();

        RequestTaskActionEmptyPayload payload = RequestTaskActionEmptyPayload.builder()
                .payloadType(RequestTaskActionPayloadType.EMPTY_PAYLOAD)
                .build();

        when(requestTaskService.findTaskById(requestTaskId)).thenReturn(requestTask);

        handler.process(requestTaskId,
                RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_CANCEL_APPLICATION,
                user,
                payload);

        verify(requestTaskService, times(1)).findTaskById(requestTaskId);
        verify(workflowService, times(1)).completeTask(processTaskId,
                Map.of(BpmnProcessConstants.REQUEST_ID, requestId,
                        BpmnProcessConstants.ORGANISATION_ACCOUNT_UPDATE_OUTCOME, CancelOutcomeConstant.CANCELLED));
        verifyNoMoreInteractions(workflowService);
    }

    @Test
    void getTypes() {
        List<RequestTaskActionType> actionTypes = handler.getTypes();

        assertEquals(List.of(RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_CANCEL_APPLICATION), actionTypes);
    }

}
