package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestMetadataType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.config.PhaseWorkflowClosureConfig;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureInitiateServiceTest {

    @InjectMocks
    private PhaseWorkflowsClosureInitiateService phaseWorkflowsClosureInitiateService;

    @Mock
    private StartProcessRequestService startProcessRequestService;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private PhaseWorkflowClosureConfig phaseWorkflowClosureConfig;

    @Test
    void isValidDate_whenDateIsToday() {
        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(LocalDate.now());

        boolean result = phaseWorkflowsClosureInitiateService.isValidDate();

        assertThat(result).isTrue();
    }

    @Test
    void isValidDate_whenDateIsNotToday() {
        when(phaseWorkflowClosureConfig.getPhase3TriggerDate())
                .thenReturn(LocalDate.now().plusDays(1));

        boolean result = phaseWorkflowsClosureInitiateService.isValidDate();

        assertThat(result).isFalse();
    }

    @Test
    void createPhaseWorkflowsClosure() {
        final Set<Long> accountIds = Set.of(1L, 2L, 3L);
        final Request request = Request.builder().build();

        when(requestQueryService
                .existByRequestTypeAndRequestStatusAndCompetentAuthority(
                        RequestType.PHASE_WORKFLOWS_CLOSURE,
                        RequestStatus.IN_PROGRESS,
                        CompetentAuthorityEnum.ENGLAND))
                .thenReturn(false);

        when(requestQueryService.findAccountIdsByTypeInAndStatus(
                Set.of(
                        RequestType.ACTION_PLAN_P3,
                        RequestType.PROGRESS_UPDATE_1_P3,
                        RequestType.PROGRESS_UPDATE_2_P3),
                RequestStatus.IN_PROGRESS))
                .thenReturn(accountIds);

        when(startProcessRequestService.startProcess(any(RequestParams.class)))
                .thenReturn(request);

        // Invoke
        phaseWorkflowsClosureInitiateService.createPhaseWorkflowsClosure();

        // Verify
        ArgumentCaptor<RequestParams> requestParamsCaptor =
                ArgumentCaptor.forClass(RequestParams.class);

        verify(startProcessRequestService, times(1)).startProcess(requestParamsCaptor.capture());

        final RequestParams requestParams = requestParamsCaptor.getValue();

        assertThat(requestParams.getType())
                .isEqualTo(RequestType.PHASE_WORKFLOWS_CLOSURE);
        assertThat(requestParams.getCompetentAuthority())
                .isEqualTo(CompetentAuthorityEnum.ENGLAND);
        assertThat(requestParams.getProcessVars())
                .containsEntry(BpmnProcessConstants.ACCOUNT_IDS, Set.copyOf(accountIds));

        final PhaseWorkflowsClosureRequestMetadata metadata =
                (PhaseWorkflowsClosureRequestMetadata) requestParams.getRequestMetadata();

        assertThat(metadata.getType())
                .isEqualTo(RequestMetadataType.PHASE_WORKFLOWS_CLOSURE);
        assertThat(metadata.getAccountStates())
                .containsOnlyKeys(1L, 2L, 3L);
        assertThat(metadata.getAccountStates().values())
                .allSatisfy(accountState ->
                        assertThat(accountState.getErrors()).isEmpty());
        assertThat(request.getSubmissionDate()).isNotNull();
        verify(requestQueryService, times(1))
                .existByRequestTypeAndRequestStatusAndCompetentAuthority(
                        RequestType.PHASE_WORKFLOWS_CLOSURE,
                        RequestStatus.IN_PROGRESS,
                        CompetentAuthorityEnum.ENGLAND);
        verify(requestQueryService, times(1))
                .findAccountIdsByTypeInAndStatus(
                        Set.of(
                                RequestType.ACTION_PLAN_P3,
                                RequestType.PROGRESS_UPDATE_1_P3,
                                RequestType.PROGRESS_UPDATE_2_P3),
                        RequestStatus.IN_PROGRESS);
    }

    @Test
    void createPhaseWorkflowsClosure_whenClosureAlreadyInProgress() {
        // Given
        when(requestQueryService
                .existByRequestTypeAndRequestStatusAndCompetentAuthority(
                        RequestType.PHASE_WORKFLOWS_CLOSURE,
                        RequestStatus.IN_PROGRESS,
                        CompetentAuthorityEnum.ENGLAND))
                .thenReturn(true);

        // Invoke / Verify
        assertThatThrownBy(() ->
                phaseWorkflowsClosureInitiateService.createPhaseWorkflowsClosure())
                .isInstanceOf(BusinessException.class);

        verify(requestQueryService, never())
                .findAccountIdsByTypeInAndStatus(anySet(), any(RequestStatus.class));

        verify(startProcessRequestService, never())
                .startProcess(any(RequestParams.class));
    }
}
