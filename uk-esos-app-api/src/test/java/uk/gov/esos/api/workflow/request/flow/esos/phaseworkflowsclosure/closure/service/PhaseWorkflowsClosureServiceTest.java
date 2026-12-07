package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.config.PhaseWorkflowClosureConfig;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;
import uk.gov.esos.api.workflowperiod.domain.WorkFlowValidPeriod;
import uk.gov.esos.api.workflowperiod.service.WorkFlowValidPeriodService;


@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureServiceTest {

    private static final String REQUEST_ID = "requestId";

    private static final LocalDate TRIGGER_DATE =LocalDate.of(2026, 12, 6);
    private static final LocalDateTime TRIGGER_DATE_TIME = LocalDateTime.of(2026, 12, 6, 12, 0);
    private static final LocalDateTime UPDATED_DATE =LocalDateTime.of(2026, 12, 5, 12, 0);

    @InjectMocks
    private PhaseWorkflowsClosureService service;

    @Mock
    private RequestService requestService;

    @Mock
    private PhaseWorkflowClosureConfig phaseWorkflowClosureConfig;

    @Mock
    private WorkFlowValidPeriodService workFlowValidPeriodService;

    @BeforeEach
    void setUp() {
        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(TRIGGER_DATE);
        when(workFlowValidPeriodService.findByTypes(anySet())).thenReturn(Collections.emptyList());
    }

    @Test
    void complete_whenFailedAccountsExist() {
        final Map<Long, PhaseWorkflowsClosureAccountState> accountStates = Map.of(
                1L, PhaseWorkflowsClosureAccountState.builder()
                        .succeeded(true)
                        .build(),
                2L, PhaseWorkflowsClosureAccountState.builder()
                        .succeeded(false)
                        .build()
        );

        final PhaseWorkflowsClosureRequestMetadata metadata =
                PhaseWorkflowsClosureRequestMetadata.builder()
                        .accountStates(accountStates)
                        .build();

        final Request batchRequest = Request.builder()
                .metadata(metadata)
                .build();

        when(requestService.findRequestById(REQUEST_ID))
                .thenReturn(batchRequest);

        // Invoke
        service.complete(REQUEST_ID);

        // Verify
        verify(requestService).findRequestById(REQUEST_ID);

        verify(requestService).updateRequestStatus(
                REQUEST_ID,
                RequestStatus.COMPLETED_WITH_FAILURES);
    }

    @Test
    void complete_whenNoFailedAccounts() {
        final Map<Long, PhaseWorkflowsClosureAccountState> accountStates = Map.of(
                1L, PhaseWorkflowsClosureAccountState.builder()
                        .succeeded(true)
                        .build(),
                2L, PhaseWorkflowsClosureAccountState.builder()
                        .succeeded(true)
                        .build()
        );

        final PhaseWorkflowsClosureRequestMetadata metadata =
                PhaseWorkflowsClosureRequestMetadata.builder()
                        .accountStates(accountStates)
                        .build();

        final Request batchRequest = Request.builder()
                .metadata(metadata)
                .build();

        when(requestService.findRequestById(REQUEST_ID))
                .thenReturn(batchRequest);

        // Invoke
        service.complete(REQUEST_ID);

        // Verify
        verify(requestService).findRequestById(REQUEST_ID);

        verify(requestService, never())
                .updateRequestStatus(anyString(), any(RequestStatus.class));
    }

    @Test
    void complete_whenPhase3WorkflowDatesAreOnOrAfterTriggerDate() {
        final WorkFlowValidPeriod period = new WorkFlowValidPeriod();

        period.setInitiateStartDate(TRIGGER_DATE_TIME);
        period.setInitiateEndDate(TRIGGER_DATE_TIME.plusDays(1));
        period.setSubmitStartDate(TRIGGER_DATE_TIME);
        period.setSubmitEndDate(TRIGGER_DATE_TIME.plusDays(2));

        final WorkFlowValidPeriod periodWithEarlierDates = new WorkFlowValidPeriod();

        periodWithEarlierDates.setInitiateStartDate(UPDATED_DATE);
        periodWithEarlierDates.setInitiateEndDate(UPDATED_DATE.minusDays(1));
        periodWithEarlierDates.setSubmitStartDate(UPDATED_DATE);
        periodWithEarlierDates.setSubmitEndDate(UPDATED_DATE.minusDays(2));

        when(workFlowValidPeriodService.findByTypes(anySet()))
                .thenReturn(List.of(period, periodWithEarlierDates));

        final PhaseWorkflowsClosureRequestMetadata metadata =
                PhaseWorkflowsClosureRequestMetadata.builder()
                        .accountStates(Map.of(
                                1L, PhaseWorkflowsClosureAccountState.builder()
                                        .succeeded(true)
                                        .build()
                        ))
                        .build();

        final Request batchRequest = Request.builder()
                .metadata(metadata)
                .build();

        when(requestService.findRequestById(REQUEST_ID))
                .thenReturn(batchRequest);

        // Invoke
        service.complete(REQUEST_ID);

        // Verify updated dates
        assertThat(period.getInitiateStartDate()).isEqualTo(UPDATED_DATE);
        assertThat(period.getInitiateEndDate()).isEqualTo(UPDATED_DATE);
        assertThat(period.getSubmitStartDate()).isEqualTo(UPDATED_DATE);
        assertThat(period.getSubmitEndDate()).isEqualTo(UPDATED_DATE);

        // Verify earlier dates remain unchanged
        assertThat(periodWithEarlierDates.getInitiateStartDate()).isEqualTo(UPDATED_DATE);
        assertThat(periodWithEarlierDates.getInitiateEndDate()).isEqualTo(UPDATED_DATE.minusDays(1));
        assertThat(periodWithEarlierDates.getSubmitStartDate()).isEqualTo(UPDATED_DATE);
        assertThat(periodWithEarlierDates.getSubmitEndDate()).isEqualTo(UPDATED_DATE.minusDays(2));

        // Verify only the three P3 workflow types are retrieved
        verify(workFlowValidPeriodService).findByTypes(Set.of(
                RequestType.ACTION_PLAN_P3,
                RequestType.PROGRESS_UPDATE_1_P3,
                RequestType.PROGRESS_UPDATE_2_P3
        ));
    }
}

