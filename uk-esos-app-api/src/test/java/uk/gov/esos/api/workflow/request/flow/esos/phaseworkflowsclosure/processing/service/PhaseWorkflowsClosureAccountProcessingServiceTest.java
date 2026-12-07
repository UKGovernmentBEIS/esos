package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.bpmn.exception.BpmnExecutionException;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.service.TerminateWorkflowsService;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.domain.PhaseWorkflowsClosureAccountProcessingRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureAccountProcessingServiceTest {

    @InjectMocks
    private PhaseWorkflowsClosureAccountProcessingService service;

    @Mock
    private RequestService requestService;

    @Mock
    private TerminateWorkflowsService terminateWorkflowsService;

    @Test
    void doProcess() throws Exception {
        final Long accountId = 1L;

        // Invoke
        service.doProcess(accountId, new PhaseWorkflowsClosureAccountState());

        // Verify
        verify(terminateWorkflowsService, times(1))
                .closeWorkflowsByAccountIdAndPhaseIn(
                        accountId, Set.of(Phase.PHASE_3));
    }

    @Test
    void doProcess_whenClosingWorkflowsFails() {
        final Long accountId = 1L;
        final String errorMessage = "Failed to close workflows";

        doThrow(new RuntimeException(errorMessage))
                .when(terminateWorkflowsService)
                .closeWorkflowsByAccountIdAndPhaseIn(
                        accountId, Set.of(Phase.PHASE_3));

        assertThatThrownBy(() ->
                service.doProcess(
                        accountId,
                        new PhaseWorkflowsClosureAccountState()))
                .isInstanceOf(BpmnExecutionException.class)
                .hasMessage("Failed to close workflows Errors: [Failed to close workflows]");

        verify(terminateWorkflowsService, times(1))
                .closeWorkflowsByAccountIdAndPhaseIn(
                        accountId, Set.of(Phase.PHASE_3));
    }

    @Test
    void markAsCompleted_withoutErrors() {
        final String requestId = "requestId";
        final String parentRequestId = "parentRequestId";
        final Long accountId = 1L;

        final PhaseWorkflowsClosureAccountState accountState =
                PhaseWorkflowsClosureAccountState.builder()
                        .errors(new ArrayList<>())
                        .build();

        final Map<Long, PhaseWorkflowsClosureAccountState> accountStates =
                new HashMap<>();

        final PhaseWorkflowsClosureRequestMetadata parentMetadata =
                PhaseWorkflowsClosureRequestMetadata.builder()
                        .accountStates(accountStates)
                        .build();

        final Request request = mock(Request.class);
        final Request parentRequest = mock(Request.class);

        final PhaseWorkflowsClosureAccountProcessingRequestMetadata metadata =
                PhaseWorkflowsClosureAccountProcessingRequestMetadata.builder()
                        .parentRequestId(parentRequestId)
                        .build();

        when(requestService.findRequestById(requestId))
                .thenReturn(request);
        when(request.getMetadata()).thenReturn(metadata);
        when(request.getAccountId()).thenReturn(accountId);

        when(requestService.findRequestById(parentRequestId))
                .thenReturn(parentRequest);
        when(parentRequest.getMetadata()).thenReturn(parentMetadata);

        // Invoke
        service.markAsCompleted(requestId, accountState);

        // Verify
        assertThat(accountState.isSucceeded()).isTrue();
        assertThat(parentMetadata.getAccountStates())
                .containsEntry(accountId, accountState);

        verify(requestService).findRequestById(requestId);
        verify(requestService).findRequestById(parentRequestId);
    }

    @Test
    void markAsCompleted_withErrors() {
        final String requestId = "requestId";
        final String parentRequestId = "parentRequestId";
        final Long accountId = 1L;

        final PhaseWorkflowsClosureAccountState accountState =
                PhaseWorkflowsClosureAccountState.builder()
                        .errors(new ArrayList<>(List.of("error1", "error2")))
                        .build();

        final Map<Long, PhaseWorkflowsClosureAccountState> accountStates = new HashMap<>();

        final PhaseWorkflowsClosureRequestMetadata parentMetadata =
                PhaseWorkflowsClosureRequestMetadata.builder()
                        .accountStates(accountStates)
                        .build();

        final Request request = mock(Request.class);
        final Request parentRequest = mock(Request.class);

        final PhaseWorkflowsClosureAccountProcessingRequestMetadata metadata =
                PhaseWorkflowsClosureAccountProcessingRequestMetadata.builder()
                        .parentRequestId(parentRequestId)
                        .build();

        when(requestService.findRequestById(requestId))
                .thenReturn(request);
        when(request.getMetadata()).thenReturn(metadata);
        when(request.getAccountId()).thenReturn(accountId);

        when(requestService.findRequestById(parentRequestId))
                .thenReturn(parentRequest);
        when(parentRequest.getMetadata()).thenReturn(parentMetadata);

        // Invoke
        service.markAsCompleted(requestId, accountState);

        // Verify
        assertThat(accountState.isSucceeded()).isFalse();
        assertThat(parentMetadata.getAccountStates())
                .containsEntry(accountId, accountState);

        verify(requestService).findRequestById(requestId);
        verify(requestService).findRequestById(parentRequestId);
    }
}
