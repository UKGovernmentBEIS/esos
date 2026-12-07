package uk.gov.esos.api.workflow.request.flow.common.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestCreateValidatorServiceTest {

    @InjectMocks
    private RequestCreateValidatorService validatorService;

    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;

    @Mock
    private RequestQueryService requestQueryService;

    @Test
    void validate() {
        final Long accountId = 1L;
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.status(OrganisationAccountStatus.LIVE)
        		.build();
        final Set<AccountStatus> applicableAccountStatuses = Set.of(
                OrganisationAccountStatus.LIVE,
                OrganisationAccountStatus.AWAITING_APPROVAL
        );
        final Set<RequestType> mutuallyExclusiveRequests = Set.of(RequestType.ORGANISATION_ACCOUNT_OPENING);

        when(requestQueryService.findRequestsByAccountAndStatus(accountId, RequestStatus.IN_PROGRESS)).thenReturn(
                List.of(Request.builder().type(RequestType.NOTIFICATION_OF_COMPLIANCE_P3).build())
        );

        // Invoke
        RequestCreateValidationResult result = validatorService
                .validate(account, applicableAccountStatuses, mutuallyExclusiveRequests, null);

        // Verify
        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(true).build());
        verify(requestQueryService, times(1)).findRequestsByAccountAndStatus(accountId, RequestStatus.IN_PROGRESS);
        verifyNoInteractions(organisationAccountQueryService);
    }

    @Test
    void validate_failed() {
        final Long accountId = 1L;
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.status(OrganisationAccountStatus.DENIED)
        		.build();
        final Set<AccountStatus> applicableAccountStatuses = Set.of(
        		OrganisationAccountStatus.LIVE,
        		OrganisationAccountStatus.AWAITING_APPROVAL
        );

        // Invoke
        RequestCreateValidationResult result = validatorService
                .validate(account, applicableAccountStatuses, Set.of(), null);

        // Verify
        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false)
                .reportedAccountStatus(OrganisationAccountStatus.DENIED)
                .applicableAccountStatuses(Set.of(
                		OrganisationAccountStatus.LIVE,
                		OrganisationAccountStatus.AWAITING_APPROVAL
                )).build());

        verifyNoInteractions(organisationAccountQueryService);
        verifyNoInteractions(requestQueryService);
    }

    @Test
    void validate_whenConflicts_thenFail() {
        final Long accountId = 1L;
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.status(OrganisationAccountStatus.LIVE)
        		.build();
        final Set<AccountStatus> applicableAccountStatuses = Set.of(
        		OrganisationAccountStatus.LIVE,
        		OrganisationAccountStatus.AWAITING_APPROVAL
        );
        final Set<RequestType> mutuallyExclusiveRequests = Set.of(RequestType.ORGANISATION_ACCOUNT_OPENING);

        when(requestQueryService.findRequestsByAccountAndStatus(accountId, RequestStatus.IN_PROGRESS)).thenReturn(
                List.of(Request.builder().type(RequestType.ORGANISATION_ACCOUNT_OPENING).build())
        );

        // Invoke
        RequestCreateValidationResult result = validatorService
                .validate(account, applicableAccountStatuses, mutuallyExclusiveRequests, null);

        // Verify
        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false)
                .blockingRequestTypes(Set.of(RequestType.ORGANISATION_ACCOUNT_OPENING)).build());

        verifyNoInteractions(organisationAccountQueryService);
        verify(requestQueryService, times(1)).findRequestsByAccountAndStatus(accountId, RequestStatus.IN_PROGRESS);
    }
    
    @Test
    void validate_whenAccountIsQualifiedForPhase_thenPass() {
        final Long accountId = 1L;

        final QualificationStatus qualificationStatus = QualificationStatus.builder()
                .phase(Phase.PHASE_3)
                .qualified(true)
                .build();

        final OrganisationAccount account = OrganisationAccount.builder()
                .id(accountId)
                .status(OrganisationAccountStatus.LIVE)
                .qualificationStatuses(List.of(qualificationStatus))
                .build();

        final Set<AccountStatus> applicableAccountStatuses = Set.of(
                OrganisationAccountStatus.LIVE,
                OrganisationAccountStatus.AWAITING_APPROVAL
        );

        RequestCreateValidationResult result = validatorService.validate(
                account,
                applicableAccountStatuses,
                Set.of(),
                Phase.PHASE_3
        );

        assertThat(result).isEqualTo(
                RequestCreateValidationResult.builder()
                        .valid(true)
                        .build()
        );

        verifyNoInteractions(requestQueryService);
        verifyNoInteractions(organisationAccountQueryService);
    }

    @Test
    void validate_whenAccountIsNotQualifiedForPhase_thenFail() {
        final Long accountId = 1L;

        final QualificationStatus qualificationStatus = QualificationStatus.builder()
                .phase(Phase.PHASE_3)
                .qualified(false)
                .build();

        final OrganisationAccount account = OrganisationAccount.builder()
                .id(accountId)
                .status(OrganisationAccountStatus.LIVE)
                .qualificationStatuses(List.of(qualificationStatus))
                .build();

        final Set<AccountStatus> applicableAccountStatuses = Set.of(
                OrganisationAccountStatus.LIVE,
                OrganisationAccountStatus.AWAITING_APPROVAL
        );

        RequestCreateValidationResult result = validatorService.validate(
                account,
                applicableAccountStatuses,
                Set.of(),
                Phase.PHASE_3
        );

        assertThat(result).isEqualTo(
                RequestCreateValidationResult.builder()
                        .valid(false)
                        .build()
        );

        verifyNoInteractions(requestQueryService);
        verifyNoInteractions(organisationAccountQueryService);
    }

    @Test
    void validate_whenNoQualificationStatusExistsForPhase_thenFail() {
        final Long accountId = 1L;

        final QualificationStatus qualificationStatus = QualificationStatus.builder()
                .phase(Phase.PHASE_4)
                .qualified(true)
                .build();

        final OrganisationAccount account = OrganisationAccount.builder()
                .id(accountId)
                .status(OrganisationAccountStatus.LIVE)
                .qualificationStatuses(List.of(qualificationStatus))
                .build();

        final Set<AccountStatus> applicableAccountStatuses = Set.of(
                OrganisationAccountStatus.LIVE,
                OrganisationAccountStatus.AWAITING_APPROVAL
        );

        RequestCreateValidationResult result = validatorService.validate(
                account,
                applicableAccountStatuses,
                Set.of(),
                Phase.PHASE_3
        );

        assertThat(result).isEqualTo(
                RequestCreateValidationResult.builder()
                        .valid(false)
                        .build()
        );

        verifyNoInteractions(requestQueryService);
        verifyNoInteractions(organisationAccountQueryService);
    }

    @Test
    void validate_whenApplicablePhaseIsNull_thenPass() {
        final Long accountId = 1L;

        final OrganisationAccount account = OrganisationAccount.builder()
                .id(accountId)
                .status(OrganisationAccountStatus.LIVE)
                .build();

        final Set<AccountStatus> applicableAccountStatuses = Set.of(
                OrganisationAccountStatus.LIVE,
                OrganisationAccountStatus.AWAITING_APPROVAL
        );

        RequestCreateValidationResult result = validatorService.validate(
                account,
                applicableAccountStatuses,
                Set.of(),
                null
        );

        assertThat(result).isEqualTo(
                RequestCreateValidationResult.builder()
                        .valid(true)
                        .build()
        );

        verifyNoInteractions(requestQueryService);
        verifyNoInteractions(organisationAccountQueryService);
    }
}
