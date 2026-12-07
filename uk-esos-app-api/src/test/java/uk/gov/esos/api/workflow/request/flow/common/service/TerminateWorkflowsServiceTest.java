package uk.gov.esos.api.workflow.request.flow.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.core.service.RequestService;

@ExtendWith(MockitoExtension.class)
class TerminateWorkflowsServiceTest {

    @InjectMocks
    private TerminateWorkflowsService terminateWorkflowsService;

    @Mock
    private WorkflowService workflowService;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private RequestService requestService;

    private static final Long ACCOUNT_ID = 1L;
    private static final String TERMINATE_REASON = "Workflow terminated by the system because the qualification status for this phase was changed.";
    private static final String CLOSE_REASON = "Workflow closed by the system because the closure date for this phase has been reached.";
    private static final Set<Phase> PHASES = Set.of(Phase.PHASE_3);

    @Test
    void shouldWithdrawCompletedWorkflowsForMatchingPhases() {
        Request completedP3Request = createRequest(
                RequestType.ACTION_PLAN_P3,
                RequestStatus.COMPLETED,
                "process-1"
        );

        Request completedP4Request = createRequest(
                RequestType.ACTION_PLAN_P4,
                RequestStatus.COMPLETED,
                "process-2"
        );

        Request excludedP3Request = createRequest(
                RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                RequestStatus.COMPLETED,
                "process-3"
        );

        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.COMPLETED))
                .thenReturn(List.of(
                        completedP3Request,
                        completedP4Request,
                        excludedP3Request
                ));
        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.IN_PROGRESS))
                .thenReturn(List.of());

        // When
        terminateWorkflowsService.terminateWorkflowsByAccountIdAndPhaseIn(
                ACCOUNT_ID, PHASES);

        // Then
        assertThat(completedP3Request.getStatus())
                .isEqualTo(RequestStatus.WITHDRAWN);
        assertThat(completedP4Request.getStatus())
                .isEqualTo(RequestStatus.COMPLETED);
        assertThat(excludedP3Request.getStatus())
                .isEqualTo(RequestStatus.COMPLETED);
        verify(requestService).addActionToRequest(
                completedP3Request,
                null,
                RequestActionType.REQUEST_WITHDRAWN,
                null
        );
        verify(requestService, never()).addActionToRequest(
                eq(completedP4Request),
                any(),
                any(),
                any()
        );
        verify(requestService, never()).addActionToRequest(
                eq(excludedP3Request),
                any(),
                any(),
                any()
        );
        verifyNoInteractions(workflowService);
    }

    @Test
    void shouldDiscontinueInProgressWorkflowsForMatchingPhases() {
        Request inProgressP3Request = createRequest(
                RequestType.ACTION_PLAN_P3,
                RequestStatus.IN_PROGRESS,
                "process-1"
        );

        Request inProgressP4Request = createRequest(
                RequestType.ACTION_PLAN_P4,
                RequestStatus.IN_PROGRESS,
                "process-2"
        );

        Request excludedP3Request = createRequest(
                RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                RequestStatus.IN_PROGRESS,
                "process-3"
        );

        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.COMPLETED))
                .thenReturn(List.of());
        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.IN_PROGRESS))
                .thenReturn(List.of(
                        inProgressP3Request,
                        inProgressP4Request,
                        excludedP3Request
                ));

        // When
        terminateWorkflowsService.terminateWorkflowsByAccountIdAndPhaseIn(
                ACCOUNT_ID, PHASES);

        // Then
        assertThat(inProgressP3Request.getStatus())
                .isEqualTo(RequestStatus.DISCONTINUED);
        assertThat(inProgressP4Request.getStatus())
                .isEqualTo(RequestStatus.IN_PROGRESS);
        assertThat(excludedP3Request.getStatus())
                .isEqualTo(RequestStatus.IN_PROGRESS);
        verify(requestService).addActionToRequest(
                inProgressP3Request,
                null,
                RequestActionType.REQUEST_DISCONTINUED,
                null
        );
        verify(workflowService).deleteProcessInstance(
                "process-1", TERMINATE_REASON);
        verify(workflowService, never())
                .deleteProcessInstance("process-2", TERMINATE_REASON);
        verify(workflowService, never())
                .deleteProcessInstance("process-3", TERMINATE_REASON);
        verify(requestService, never()).addActionToRequest(
                eq(inProgressP4Request),
                any(),
                any(),
                any()
        );
        verify(requestService, never()).addActionToRequest(
                eq(excludedP3Request),
                any(),
                any(),
                any()
        );
    }

    @Test
    void shouldHandleCompletedAndInProgressWorkflowsTogether() {
        Request completedRequest = createRequest(
                RequestType.ACTION_PLAN_P3,
                RequestStatus.COMPLETED,
                "process-1"
        );

        Request inProgressRequest = createRequest(
                RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.IN_PROGRESS,
                "process-2"
        );

        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.COMPLETED))
                .thenReturn(List.of(completedRequest));

        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.IN_PROGRESS))
                .thenReturn(List.of(inProgressRequest));

        // When
        terminateWorkflowsService.terminateWorkflowsByAccountIdAndPhaseIn(
                ACCOUNT_ID, PHASES);

        // Then
        assertThat(completedRequest.getStatus())
                .isEqualTo(RequestStatus.WITHDRAWN);
        assertThat(inProgressRequest.getStatus())
                .isEqualTo(RequestStatus.DISCONTINUED);
        verify(requestService).addActionToRequest(
                completedRequest,
                null,
                RequestActionType.REQUEST_WITHDRAWN,
                null
        );
        verify(requestService).addActionToRequest(
                inProgressRequest,
                null,
                RequestActionType.REQUEST_DISCONTINUED,
                null
        );
        verify(workflowService).deleteProcessInstance(
                "process-2", TERMINATE_REASON);
    }

    @Test
    void shouldDoNothingWhenNoRequestsMatchThePhases() {
        Request completedP4Request = createRequest(
                RequestType.ACTION_PLAN_P4,
                RequestStatus.COMPLETED,
                "process-1"
        );

        Request inProgressP4Request = createRequest(
                RequestType.ACTION_PLAN_P4,
                RequestStatus.IN_PROGRESS,
                "process-2"
        );

        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.COMPLETED))
                .thenReturn(List.of(completedP4Request));
        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.IN_PROGRESS))
                .thenReturn(List.of(inProgressP4Request));

        // When
        terminateWorkflowsService.terminateWorkflowsByAccountIdAndPhaseIn(
                ACCOUNT_ID, PHASES);

        // Then
        assertThat(completedP4Request.getStatus())
                .isEqualTo(RequestStatus.COMPLETED);
        assertThat(inProgressP4Request.getStatus())
                .isEqualTo(RequestStatus.IN_PROGRESS);
        verifyNoInteractions(requestService, workflowService);
    }
    
    @Test
    void shouldCloseInProgressWorkflowsForMatchingPhases() {
        Request inProgressP3Request1 = createRequest(
                RequestType.ACTION_PLAN_P3,
                RequestStatus.IN_PROGRESS,
                "process-1"
        );

        Request inProgressP3Request2 = createRequest(
                RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.IN_PROGRESS,
                "process-2"
        );

        Request inProgressP4Request = createRequest(
                RequestType.ACTION_PLAN_P4,
                RequestStatus.IN_PROGRESS,
                "process-3"
        );

        Request excludedP3Request = createRequest(
                RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                RequestStatus.IN_PROGRESS,
                "process-4"
        );

        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.IN_PROGRESS))
                .thenReturn(List.of(
                        inProgressP3Request1,
                        inProgressP3Request2,
                        inProgressP4Request,
                        excludedP3Request
                ));

        // When
        terminateWorkflowsService.closeWorkflowsByAccountIdAndPhaseIn(ACCOUNT_ID, PHASES);

        // Then
        assertThat(inProgressP3Request1.getStatus())
                .isEqualTo(RequestStatus.CLOSED);
        assertThat(inProgressP3Request2.getStatus())
                .isEqualTo(RequestStatus.CLOSED);
        assertThat(inProgressP4Request.getStatus())
                .isEqualTo(RequestStatus.IN_PROGRESS);
        assertThat(excludedP3Request.getStatus())
                .isEqualTo(RequestStatus.IN_PROGRESS);

        verify(requestQueryService).findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.IN_PROGRESS);

        verify(requestService).addActionToRequest(
                inProgressP3Request1,
                null,
                RequestActionType.REQUEST_CLOSED,
                null
        );
        verify(requestService).addActionToRequest(
                inProgressP3Request2,
                null,
                RequestActionType.REQUEST_CLOSED,
                null
        );

        verify(requestService, never()).addActionToRequest(
                eq(inProgressP4Request), any(), any(), any()
        );
        verify(requestService, never()).addActionToRequest(
                eq(excludedP3Request), any(), any(), any()
        );

        verify(workflowService).deleteProcessInstance("process-1", CLOSE_REASON);
        verify(workflowService).deleteProcessInstance("process-2", CLOSE_REASON);
        verify(workflowService, never()).deleteProcessInstance("process-3", CLOSE_REASON);
        verify(workflowService, never()).deleteProcessInstance("process-4", CLOSE_REASON);
    }

    private Request createRequest(
            RequestType type,
            RequestStatus status,
            String processInstanceId) {

        return Request.builder()
                .type(type)
                .accountId(ACCOUNT_ID)
                .status(status)
                .processInstanceId(processInstanceId)
                .build();
    }
}
