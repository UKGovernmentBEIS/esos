package uk.gov.esos.api.migration.qualificationstatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.migration.ExecutionMode;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestRepository;

@ExtendWith(MockitoExtension.class)
class Phase3QualificationWorkflowStatusMigrationServiceTest {

    @InjectMocks
    private Phase3QualificationWorkflowStatusMigrationService service;

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private Phase3QualificationWorkflowStatusUpdateService phase3QualificationWorkflowStatusUpdateService;

    private static final Set<RequestType> PHASE_3_WORKFLOWS = Set.of(
            RequestType.ACTION_PLAN_P3, RequestType.PROGRESS_UPDATE_1_P3, RequestType.PROGRESS_UPDATE_2_P3);
    private static final Set<RequestStatus> STATUSES = Set.of(RequestStatus.COMPLETED, RequestStatus.IN_PROGRESS);

    @Test
    void shouldReportMismatchesWithoutUpdatingWorkflowsInReadMode() {
        when(requestRepository.findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase(PHASE_3_WORKFLOWS, STATUSES, Phase.PHASE_3))
                .thenReturn(List.of(
                        createRequest("AP000001-P3", 1L, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED),
                        createRequest("PU1000001-P3", 1L, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS),
                        createRequest("PU2000002-P3", 2L, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.COMPLETED)));

        // When
        List<String> results = service.migrate(ExecutionMode.READ);

        // Then
        assertThat(results).containsExactly(
                "account 1: AP000001-P3 (ACTION_PLAN_P3) COMPLETED -> WITHDRAWN",
                "account 1: PU1000001-P3 (PROGRESS_UPDATE_1_P3) IN_PROGRESS -> DISCONTINUED",
                "account 2: PU2000002-P3 (PROGRESS_UPDATE_2_P3) COMPLETED -> WITHDRAWN",
                "READ: 2 accounts with mismatches found, 0 fixed, 0 failed");
        verifyNoInteractions(phase3QualificationWorkflowStatusUpdateService);
    }

    @Test
    void shouldUpdateWorkflowStatusesOncePerAccountInUpdateMode() {
        when(requestRepository.findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase(PHASE_3_WORKFLOWS, STATUSES, Phase.PHASE_3))
                .thenReturn(List.of(
                        createRequest("AP000001-P3", 1L, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED),
                        createRequest("PU1000001-P3", 1L, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS),
                        createRequest("AP000002-P3", 2L, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)));

        // When
        List<String> results = service.migrate(ExecutionMode.UPDATE);

        // Then
        assertThat(results).containsExactly(
                "account 1: AP000001-P3 (ACTION_PLAN_P3) COMPLETED -> WITHDRAWN",
                "account 1: PU1000001-P3 (PROGRESS_UPDATE_1_P3) IN_PROGRESS -> DISCONTINUED",
                "account 2: AP000002-P3 (ACTION_PLAN_P3) IN_PROGRESS -> DISCONTINUED",
                "UPDATE: 2 accounts with mismatches found, 2 fixed, 0 failed");
        verify(phase3QualificationWorkflowStatusUpdateService).updateWorkflowStatuses(1L);
        verify(phase3QualificationWorkflowStatusUpdateService).updateWorkflowStatuses(2L);
        verifyNoMoreInteractions(phase3QualificationWorkflowStatusUpdateService);
    }

    @Test
    void shouldReportFailedAccountAndContinueWithNextAccountInUpdateMode() {
        when(requestRepository.findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase(PHASE_3_WORKFLOWS, STATUSES, Phase.PHASE_3))
                .thenReturn(List.of(
                        createRequest("AP000001-P3", 1L, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED),
                        createRequest("PU1000001-P3", 1L, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS),
                        createRequest("AP000002-P3", 2L, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED)));
        doThrow(new RuntimeException("Workflow error", new IllegalStateException("No process instance found")))
                .when(phase3QualificationWorkflowStatusUpdateService).updateWorkflowStatuses(1L);

        // When
        List<String> results = service.migrate(ExecutionMode.UPDATE);

        // Then
        assertThat(results).containsExactly(
                "ERROR: account 1 not updated (AP000001-P3, PU1000001-P3): No process instance found",
                "account 2: AP000002-P3 (ACTION_PLAN_P3) COMPLETED -> WITHDRAWN",
                "UPDATE: 2 accounts with mismatches found, 1 fixed, 1 failed");
        verify(phase3QualificationWorkflowStatusUpdateService).updateWorkflowStatuses(2L);
    }

    @Test
    void shouldReportNoMismatchesWhenNoWorkflowNeedsUpdate() {
        when(requestRepository.findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase(PHASE_3_WORKFLOWS, STATUSES, Phase.PHASE_3))
                .thenReturn(List.of());

        // When
        List<String> results = service.migrate(ExecutionMode.UPDATE);

        // Then
        assertThat(results).containsExactly("UPDATE: 0 accounts with mismatches found, 0 fixed, 0 failed");
        verifyNoInteractions(phase3QualificationWorkflowStatusUpdateService);
    }

    private Request createRequest(String id, Long accountId, RequestType type, RequestStatus status) {
        return Request.builder()
                .id(id)
                .accountId(accountId)
                .type(type)
                .status(status)
                .build();
    }
}
