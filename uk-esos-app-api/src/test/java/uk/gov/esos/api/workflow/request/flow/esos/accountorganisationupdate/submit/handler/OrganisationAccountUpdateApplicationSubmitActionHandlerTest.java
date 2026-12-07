package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.handler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestTaskService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestTaskActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateOutcome;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service.OrganisationAccountUpdateAddSubmittedRequestActionService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service.OrganisationAccountUpdateSubmitService;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateApplicationSubmitActionHandlerTest {

    @InjectMocks
    private OrganisationAccountUpdateApplicationSubmitActionHandler handler;

    @Mock
    private RequestTaskService requestTaskService;

    @Mock
    private OrganisationAccountUpdateSubmitService submitService;

    @Mock
    private OrganisationAccountUpdateAddSubmittedRequestActionService addSubmittedRequestActionService;

    @Mock
    private WorkflowService workflowService;

    @ParameterizedTest
    @EnumSource(value = OrganisationAccountUpdateOutcome.class, names = {"DIRECT_APPLY", "REVIEW_REQUIRED"})
    void process(OrganisationAccountUpdateOutcome outcome) {
        final Long requestTaskId = 1L;
        final String processTaskId = "processTaskId";
        final String requestId = "ACU00015-1";
        final RequestTask requestTask = RequestTask.builder()
                .request(Request.builder().id(requestId).build())
                .processTaskId(processTaskId)
                .build();

        final String userId = "userId";

        when(requestTaskService.findTaskById(requestTaskId)).thenReturn(requestTask);
        when(submitService.submit(requestTask)).thenReturn(outcome);

        handler.process(requestTaskId, RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_APPLICATION,
                AppUser.builder().userId(userId).build(), emptyPayload());

        final InOrder inOrder = inOrder(submitService, addSubmittedRequestActionService, workflowService);
        verify(requestTaskService, times(1)).findTaskById(requestTaskId);
        inOrder.verify(submitService, times(1)).submit(requestTask);
        inOrder.verify(addSubmittedRequestActionService, times(1)).addRequestAction(requestTask.getRequest(), userId);
        inOrder.verify(workflowService, times(1)).completeTask(processTaskId,
                Map.of(BpmnProcessConstants.REQUEST_ID,
                        requestId,
                        BpmnProcessConstants.ORGANISATION_ACCOUNT_UPDATE_OUTCOME,
                        outcome.name()));
        assertThat(requestTask.getRequest().getSubmissionDate()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(value = ErrorCode.class, names = {"ACCOUNT_REGISTRATION_NUMBER_ALREADY_EXISTS", "ORGANISATION_ACCOUNT_UPDATE_NO_CHANGES"})
    void process_submitRejected_taskNotCompleted(ErrorCode errorCode) {
        final Long requestTaskId = 1L;
        final RequestTask requestTask = RequestTask.builder()
                .request(Request.builder().id("ACU00015-1").build())
                .processTaskId("processTaskId")
                .build();

        when(requestTaskService.findTaskById(requestTaskId)).thenReturn(requestTask);
        when(submitService.submit(requestTask))
                .thenThrow(new BusinessException(errorCode));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                handler.process(requestTaskId, RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_APPLICATION,
                        AppUser.builder().build(), emptyPayload()));

        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(requestTask.getRequest().getSubmissionDate()).isNull();
        verifyNoInteractions(addSubmittedRequestActionService, workflowService);
    }

    @Test
    void getTypes() {
        assertThat(handler.getTypes()).containsExactly(RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_APPLICATION);
    }

    private RequestTaskActionEmptyPayload emptyPayload() {
        return RequestTaskActionEmptyPayload.builder()
                .payloadType(RequestTaskActionPayloadType.EMPTY_PAYLOAD)
                .build();
    }
}
