package uk.gov.esos.api.migration.qualificationstatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.service.TerminateWorkflowsService;

@ExtendWith(MockitoExtension.class)
class Phase3QualificationWorkflowStatusUpdateServiceTest {

    private Phase3QualificationWorkflowStatusUpdateService service;

    @Mock
    private WorkflowService workflowService;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private RequestService requestService;

    private static final Long ACCOUNT_ID = 1L;

    @BeforeEach
    void setUp() {
        service = new Phase3QualificationWorkflowStatusUpdateService(
                new TerminateWorkflowsService(workflowService, requestQueryService, requestService));
    }

    @Test
    void shouldWithdrawCompletedAndDiscontinueInProgressPhase3Workflows() {
        Request completedActionPlan = createRequest(RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED, "process-1");
        Request completedNoc = createRequest(RequestType.NOTIFICATION_OF_COMPLIANCE_P3, RequestStatus.COMPLETED, "process-2");
        Request completedAccountClosure = createRequest(RequestType.ACCOUNT_CLOSURE, RequestStatus.COMPLETED, "process-3");
        Request inProgressProgressUpdate = createRequest(RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS, "process-4");
        Request inProgressP4ActionPlan = createRequest(RequestType.ACTION_PLAN_P4, RequestStatus.IN_PROGRESS, "process-5");
        Request inProgressAccountUpdate = createRequest(RequestType.ORGANISATION_ACCOUNT_UPDATE, RequestStatus.IN_PROGRESS, "process-6");

        when(requestQueryService.findRequestsByAccountAndStatus(ACCOUNT_ID, RequestStatus.COMPLETED))
                .thenReturn(List.of(completedActionPlan, completedNoc, completedAccountClosure));
        when(requestQueryService.findRequestsByAccountAndStatus(ACCOUNT_ID, RequestStatus.IN_PROGRESS))
                .thenReturn(List.of(inProgressProgressUpdate, inProgressP4ActionPlan, inProgressAccountUpdate));

        // When
        service.updateWorkflowStatuses(ACCOUNT_ID);

        // Then
        assertThat(completedActionPlan.getStatus()).isEqualTo(RequestStatus.WITHDRAWN);
        assertThat(inProgressProgressUpdate.getStatus()).isEqualTo(RequestStatus.DISCONTINUED);
        assertThat(List.of(completedNoc, completedAccountClosure))
                .extracting(Request::getStatus)
                .containsOnly(RequestStatus.COMPLETED);
        assertThat(List.of(inProgressP4ActionPlan, inProgressAccountUpdate))
                .extracting(Request::getStatus)
                .containsOnly(RequestStatus.IN_PROGRESS);

        verify(requestService).addActionToRequest(completedActionPlan, null, RequestActionType.REQUEST_WITHDRAWN, null);
        verify(requestService).addActionToRequest(inProgressProgressUpdate, null, RequestActionType.REQUEST_DISCONTINUED, null);
        verifyNoMoreInteractions(requestService);
        verify(workflowService).deleteProcessInstance(eq("process-4"), anyString());
        verifyNoMoreInteractions(workflowService);
    }

    private Request createRequest(RequestType type, RequestStatus status, String processInstanceId) {
        return Request.builder()
                .type(type)
                .accountId(ACCOUNT_ID)
                .status(status)
                .processInstanceId(processInstanceId)
                .build();
    }
}
