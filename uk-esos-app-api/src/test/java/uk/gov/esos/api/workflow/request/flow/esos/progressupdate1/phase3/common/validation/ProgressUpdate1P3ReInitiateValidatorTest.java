package uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase3.common.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.authorization.rules.domain.Scope;
import uk.gov.esos.api.authorization.rules.services.resource.AccountAuthorizationResourceService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.dto.RequestDetailsDTO;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.ReportRelatedRequestCreateActionPayload;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateAccountStatusValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateRequestTypeValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase3.common.domain.NotificationOfComplianceP3RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.config.PhaseWorkflowClosureConfig;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase3.common.domain.ProgressUpdate1P3RequestMetadata;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressUpdate1P3ReInitiateValidatorTest {

    @InjectMocks
    private ProgressUpdate1P3ReInitiateValidator validator;

    @Mock
    private RequestCreateValidatorService requestCreateValidatorService;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private AccountAuthorizationResourceService accountAuthorizationResourceService;
    
    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;
    
    @Mock
    private PhaseWorkflowClosureConfig phaseWorkflowClosureConfig;

    @Test
    void getType() {
        assertThat(validator.getType()).isEqualTo(RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3);
    }

    @Test
    void validateAction() {
        final AppUser appUser = AppUser.builder().build();
        final Long accountId = 1L;
        final String requestId = "PU1000001-P3";
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.qualificationStatuses(List.of(QualificationStatus.builder().phase(Phase.PHASE_3).qualified(true).build()))
        		.build();
        final ReportRelatedRequestCreateActionPayload createActionPayload =
                ReportRelatedRequestCreateActionPayload.builder().requestId(requestId).build();

        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO(requestId, RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED, LocalDateTime.now(), ProgressUpdate1P3RequestMetadata.builder().build());

        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(LocalDate.now().plusDays(1));
        when(requestQueryService.findRequestDetailsByIdAndAccountId(requestId, accountId)).thenReturn(requestDetailsDTO);
        when(accountAuthorizationResourceService.hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name()))
                .thenReturn(true);
        when(requestCreateValidatorService.validateAccountStatuses(account, Set.of(OrganisationAccountStatus.LIVE)))
                .thenReturn(RequestCreateAccountStatusValidationResult.builder().valid(true).build());
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.isQualifiedForPhase(account, Phase.PHASE_3)).thenReturn(true);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId, createActionPayload, appUser);

        // Verify
        assertThat(result.isValid()).isTrue();
        verify(requestQueryService, times(1)).findRequestDetailsByIdAndAccountId(requestId, accountId);
        verify(accountAuthorizationResourceService, times(1))
                .hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name());
        verify(requestCreateValidatorService, times(1))
                .validateAccountStatuses(account, Set.of(OrganisationAccountStatus.LIVE));
        verify(organisationAccountQueryService, times(1)).getAccountById(accountId);
        verify(requestCreateValidatorService, times(1)).isQualifiedForPhase(account, Phase.PHASE_3);
    }

    @Test
    void validateAction_account_status_not_valid() {
        final AppUser appUser = AppUser.builder().build();
        final Long accountId = 1L;
        final String requestId = "PU1000001-P3";
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.qualificationStatuses(List.of(QualificationStatus.builder().phase(Phase.PHASE_3).qualified(true).build()))
        		.build();
        final ReportRelatedRequestCreateActionPayload createActionPayload =
                ReportRelatedRequestCreateActionPayload.builder().requestId(requestId).build();

        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO(requestId, RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED, LocalDateTime.now(), ProgressUpdate1P3RequestMetadata.builder().build());

        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(LocalDate.now().plusDays(1));
        when(requestQueryService.findRequestDetailsByIdAndAccountId(requestId, accountId)).thenReturn(requestDetailsDTO);
        when(accountAuthorizationResourceService.hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name()))
                .thenReturn(true);
        when(requestCreateValidatorService.validateAccountStatuses(account, Set.of(OrganisationAccountStatus.LIVE)))
                .thenReturn(RequestCreateAccountStatusValidationResult.builder().valid(false).build());
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.isQualifiedForPhase(account, Phase.PHASE_3)).thenReturn(true);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId, createActionPayload, appUser);

        // Verify
        assertThat(result.isValid()).isFalse();
        verify(requestQueryService, times(1)).findRequestDetailsByIdAndAccountId(requestId, accountId);
        verify(accountAuthorizationResourceService, times(1))
                .hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name());
        verify(requestCreateValidatorService, times(1))
                .validateAccountStatuses(account, Set.of(OrganisationAccountStatus.LIVE));
    }

    @Test
    void validateAction_permission_not_valid() {
        final AppUser appUser = AppUser.builder().build();
        final Long accountId = 1L;
        final String requestId = "PU1000001-P3";
        final ReportRelatedRequestCreateActionPayload createActionPayload =
                ReportRelatedRequestCreateActionPayload.builder().requestId(requestId).build();

        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO(requestId, RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED, LocalDateTime.now(), ProgressUpdate1P3RequestMetadata.builder().build());

        when(requestQueryService.findRequestDetailsByIdAndAccountId(requestId, accountId)).thenReturn(requestDetailsDTO);
        when(accountAuthorizationResourceService.hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name()))
                .thenReturn(false);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId, createActionPayload, appUser);

        // Verify
        assertThat(result.isValid()).isFalse();
        verify(requestQueryService, times(1)).findRequestDetailsByIdAndAccountId(requestId, accountId);
        verify(accountAuthorizationResourceService, times(1))
                .hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name());
    }
    
    @Test
    void validateAction_phase_not_valid() {
        final AppUser appUser = AppUser.builder().build();
        final Long accountId = 1L;
        final String requestId = "PU1000001-P3";
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.qualificationStatuses(List.of(QualificationStatus.builder().phase(Phase.PHASE_4).qualified(true).build()))
        		.build();
        final ReportRelatedRequestCreateActionPayload createActionPayload =
                ReportRelatedRequestCreateActionPayload.builder().requestId(requestId).build();

        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO(requestId, RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED, LocalDateTime.now(), NotificationOfComplianceP3RequestMetadata.builder().build());

        when(requestQueryService.findRequestDetailsByIdAndAccountId(requestId, accountId)).thenReturn(requestDetailsDTO);
        when(accountAuthorizationResourceService.hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name()))
                .thenReturn(true);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.isQualifiedForPhase(account, Phase.PHASE_3)).thenReturn(false);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId, createActionPayload, appUser);

        // Verify
        assertThat(result.isValid()).isFalse();
        verify(requestQueryService, times(1)).findRequestDetailsByIdAndAccountId(requestId, accountId);
        verify(accountAuthorizationResourceService, times(1))
                .hasUserScopeToAccountAndResourceSubType(appUser, accountId, Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_1_P3.name());
        verify(organisationAccountQueryService, times(1)).getAccountById(accountId);
        verify(requestCreateValidatorService, times(1)).isQualifiedForPhase(account, Phase.PHASE_3);
    }

    @Test
    void validateAction_request_type_not_valid() {
        final AppUser appUser = AppUser.builder().build();
        final Long accountId = 1L;
        final String requestId = "PU1000001-P3";
        final ReportRelatedRequestCreateActionPayload createActionPayload =
                ReportRelatedRequestCreateActionPayload.builder().requestId(requestId).build();

        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO(requestId, RequestType.ORGANISATION_ACCOUNT_OPENING,
                RequestStatus.COMPLETED, LocalDateTime.now(), ProgressUpdate1P3RequestMetadata.builder().build());

        when(requestQueryService.findRequestDetailsByIdAndAccountId(requestId, accountId)).thenReturn(requestDetailsDTO);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId, createActionPayload, appUser);

        assertThat(result.isValid()).isFalse();

        // Verify
        verify(requestQueryService, times(1)).findRequestDetailsByIdAndAccountId(requestId, accountId);
    }

    @Test
    void validateRequestType() {
        final Long accountId = 1L;
        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO("PU1000001-P3", RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED, LocalDateTime.now(), ProgressUpdate1P3RequestMetadata.builder().build());

        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(LocalDate.now().plusDays(1));
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.COMPLETED)).thenReturn(false);

        // Invoke
        RequestCreateRequestTypeValidationResult result = validator.validateRequestType(accountId, requestDetailsDTO);

        // Verify
        assertThat(result.isValid()).isTrue();
    }

    @Test
    void validateRequestType_In_progress_not_valid() {
        final Long accountId = 1L;
        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO("PU1000001-P3", RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.IN_PROGRESS, LocalDateTime.now(), ProgressUpdate1P3RequestMetadata.builder().build());
        
        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(LocalDate.now().plusDays(1));
        
        // Invoke
        RequestCreateRequestTypeValidationResult result = validator.validateRequestType(accountId, requestDetailsDTO);

        // Verify
        assertThat(result.isValid()).isFalse();
    }

    @Test
    void validateRequestType_progressUpdate_exist_not_valid() {
        final Long accountId = 1L;
        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO("PU100001-P3", RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED, LocalDateTime.now(), ProgressUpdate1P3RequestMetadata.builder().build());

        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(LocalDate.now().plusDays(1));
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.COMPLETED)).thenReturn(true);

        // Invoke
        RequestCreateRequestTypeValidationResult result = validator.validateRequestType(accountId, requestDetailsDTO);

        // Verify
        assertThat(result.isValid()).isFalse();
    }
    
    @Test
    void validateRequestType_phase3WorkflowClosed() {
        final Long accountId = 1L;
        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO(
                "PU1000001-P3",
                RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED,
                LocalDateTime.now(),
                ProgressUpdate1P3RequestMetadata.builder().build()
        );

        when(phaseWorkflowClosureConfig.getPhase3TriggerDate()).thenReturn(LocalDate.now());

        // Invoke
        RequestCreateRequestTypeValidationResult result =
                validator.validateRequestType(accountId, requestDetailsDTO);

        // Verify
        assertThat(result.isValid()).isFalse();
        verifyNoInteractions(requestQueryService);
    }
    
    @Test
    void validateRequestType_phase3WorkflowClosed_triggerDateInPast() {
        final Long accountId = 1L;
        final RequestDetailsDTO requestDetailsDTO = new RequestDetailsDTO(
                "PU1000001-P3",
                RequestType.PROGRESS_UPDATE_1_P3,
                RequestStatus.COMPLETED,
                LocalDateTime.now(),
                ProgressUpdate1P3RequestMetadata.builder().build()
        );

        when(phaseWorkflowClosureConfig.getPhase3TriggerDate())
                .thenReturn(LocalDate.now().minusDays(1));

        // Invoke
        RequestCreateRequestTypeValidationResult result =
                validator.validateRequestType(accountId, requestDetailsDTO);

        // Verify
        assertThat(result.isValid()).isFalse();
        verifyNoInteractions(requestQueryService);
    }

    @Test
    void getApplicableAccountStatuses() {
        assertThat(validator.getApplicableAccountStatuses()).containsExactly(OrganisationAccountStatus.LIVE);
    }

    @Test
    void getReferableRequestType() {
        assertThat(validator.getReferableRequestType()).isEqualTo(RequestType.PROGRESS_UPDATE_1_P3);
    }
    
    @Test
    void getApplicablePhase() {
        assertThat(validator.getApplicablePhase()).isEqualTo(Phase.PHASE_3);
    }
}