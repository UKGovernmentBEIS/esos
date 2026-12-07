package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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

import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.service.TerminateWorkflowsService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateQualificationStatusChangeServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateQualificationStatusChangeService service;

    @Mock
    private RequestService requestService;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private TerminateWorkflowsService terminateWorkflowsService;

    private static final Long ACCOUNT_ID = 1L;
    private static final String REQUEST_ID = "request-id";

    @Test
    void shouldRevertWithdrawnWorkflowsToCompletedWhenQualificationChangesToTrue() {
        OrganisationAccountPayload originalDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, false)
        );
        OrganisationAccountPayload updatedDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, true)
        );

        Request request = createUpdateRequest(originalDetails, updatedDetails);

        Request withdrawnRequest = Request.builder()
                .type(RequestType.ACTION_PLAN_P3)
                .accountId(ACCOUNT_ID)
                .status(RequestStatus.WITHDRAWN)
                .build();

        when(requestService.findRequestById(REQUEST_ID)).thenReturn(request);
        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.WITHDRAWN))
                .thenReturn(List.of(withdrawnRequest));

        // When
        service.handleQualificationStatusChanges(REQUEST_ID);

        // Then
        assertThat(withdrawnRequest.getStatus()).isEqualTo(RequestStatus.COMPLETED);
        verify(requestService).addActionToRequest(
                withdrawnRequest,
                null,
                RequestActionType.REQUEST_WITHDRAWN_REVERTED,
                null
        );
        verify(terminateWorkflowsService, never())
                .terminateWorkflowsByAccountIdAndPhaseIn(anyLong(), anySet());
    }

    @Test
    void shouldTerminateWorkflowsWhenQualificationChangesToFalse() {
        OrganisationAccountPayload originalDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, true)
        );
        OrganisationAccountPayload updatedDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, false)
        );

        Request request = createUpdateRequest(originalDetails, updatedDetails);

        when(requestService.findRequestById(REQUEST_ID)).thenReturn(request);

        // When
        service.handleQualificationStatusChanges(REQUEST_ID);

        // Then
        verify(terminateWorkflowsService).terminateWorkflowsByAccountIdAndPhaseIn(ACCOUNT_ID, Set.of(Phase.PHASE_3));
        verify(requestQueryService, never()).findRequestsByAccountAndStatus(ACCOUNT_ID, RequestStatus.WITHDRAWN);
    }

    @Test
    void shouldHandleBothQualificationTransitionsForDifferentPhases() {
        OrganisationAccountPayload originalDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, false),
                qualificationStatus(Phase.PHASE_4, true)
        );
        OrganisationAccountPayload updatedDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, true),
                qualificationStatus(Phase.PHASE_4, false)
        );

        Request request = createUpdateRequest(originalDetails, updatedDetails);

        Request withdrawnRequest = Request.builder()
                .type(RequestType.ACTION_PLAN_P3)
                .accountId(ACCOUNT_ID)
                .status(RequestStatus.WITHDRAWN)
                .build();

        when(requestService.findRequestById(REQUEST_ID)).thenReturn(request);
        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.WITHDRAWN))
                .thenReturn(List.of(withdrawnRequest));

        // When
        service.handleQualificationStatusChanges(REQUEST_ID);

        // Then
        assertThat(withdrawnRequest.getStatus()).isEqualTo(RequestStatus.COMPLETED);
        verify(requestService).addActionToRequest(
                withdrawnRequest,
                null,
                RequestActionType.REQUEST_WITHDRAWN_REVERTED,
                null
        );
        verify(terminateWorkflowsService).terminateWorkflowsByAccountIdAndPhaseIn(ACCOUNT_ID, Set.of(Phase.PHASE_4));
    }

    @Test
    void shouldDoNothingWhenQualificationStatusesHaveNotChanged() {
        OrganisationAccountPayload originalDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, true),
                qualificationStatus(Phase.PHASE_4, false)
        );
        OrganisationAccountPayload updatedDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, true),
                qualificationStatus(Phase.PHASE_4, false)
        );

        Request request = createUpdateRequest(originalDetails, updatedDetails);

        when(requestService.findRequestById(REQUEST_ID)).thenReturn(request);

        // When
        service.handleQualificationStatusChanges(REQUEST_ID);

        // Then
        verifyNoInteractions(requestQueryService);
        verifyNoInteractions(terminateWorkflowsService);
        verify(requestService, never()).addActionToRequest(any(), any(), any(), any());
    }

    @Test
    void shouldCompleteOnlyWithdrawnWorkflowsForPhasesChangedToTrue() {
        OrganisationAccountPayload originalDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, false)
        );
        OrganisationAccountPayload updatedDetails = organisationAccountPayload(
                qualificationStatus(Phase.PHASE_3, true)
        );

        Request request = createUpdateRequest(originalDetails, updatedDetails);

        Request withdrawnP3Request = Request.builder()
                .type(RequestType.ACTION_PLAN_P3)
                .accountId(ACCOUNT_ID)
                .status(RequestStatus.WITHDRAWN)
                .build();

        Request withdrawnP4Request = Request.builder()
                .type(RequestType.ACTION_PLAN_P4)
                .accountId(ACCOUNT_ID)
                .status(RequestStatus.WITHDRAWN)
                .build();

        when(requestService.findRequestById(REQUEST_ID)).thenReturn(request);
        when(requestQueryService.findRequestsByAccountAndStatus(
                ACCOUNT_ID, RequestStatus.WITHDRAWN))
                .thenReturn(List.of(withdrawnP3Request, withdrawnP4Request));

        // When
        service.handleQualificationStatusChanges(REQUEST_ID);

        // Then
        assertThat(withdrawnP3Request.getStatus()).isEqualTo(RequestStatus.COMPLETED);
        assertThat(withdrawnP4Request.getStatus()).isEqualTo(RequestStatus.WITHDRAWN);
        verify(requestService).addActionToRequest(
                withdrawnP3Request,
                null,
                RequestActionType.REQUEST_WITHDRAWN_REVERTED,
                null
        );
        verify(requestService, never()).addActionToRequest(
                eq(withdrawnP4Request),
                isNull(),
                isNull(),
                isNull()
        );
    }

    private Request createUpdateRequest(
            OrganisationAccountPayload originalDetails,
            OrganisationAccountPayload updatedDetails) {

        return Request.builder()
                .accountId(ACCOUNT_ID)
                .payload(OrganisationAccountUpdateRequestPayload.builder()
                        .originalDetails(originalDetails)
                        .updatedDetails(updatedDetails)
                        .build())
                .build();
    }

    private OrganisationAccountPayload organisationAccountPayload(
            QualificationStatusDTO... statuses) {

        return OrganisationAccountPayload.builder()
                .qualificationStatuses(List.of(statuses))
                .build();
    }

    private QualificationStatusDTO qualificationStatus(
            Phase phase, boolean qualified) {

        return QualificationStatusDTO.builder()
                .phase(phase)
                .qualified(qualified)
                .build();
    }
}
