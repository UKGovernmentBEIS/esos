package uk.gov.esos.api.workflow.request.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.authorization.rules.services.resource.AccountRequestAuthorizationResourceService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.enumeration.AccountType;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestRepository;
import uk.gov.esos.api.workflow.request.core.validation.EnabledWorkflowValidator;
import uk.gov.esos.api.workflow.request.flow.common.domain.ReportRelatedRequestCreateActionPayload;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateByAccountValidator;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateByRequestValidator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailableRequestServiceTest {

    private AvailableRequestService availableRequestService;

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private AccountRequestAuthorizationResourceService accountRequestAuthorizationResourceService;

    @Mock
    private AvailableRequestServiceTest.TestRequestCreateValidatorA requestCreateValidatorA;

    @Mock
    private AvailableRequestServiceTest.TestRequestCreateValidatorB requestCreateValidatorB;

    @Mock
    private AvailableRequestServiceTest.TestRequestCreateValidatorC requestCreateValidatorC;

    @Mock
    private EnabledWorkflowValidator enabledWorkflowValidator;

    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;

    @BeforeEach
    public void setUp() {
        ArrayList<RequestCreateByAccountValidator> requestCreateByAccountValidators = new ArrayList<>();
        requestCreateByAccountValidators.add(requestCreateValidatorA);
        requestCreateByAccountValidators.add(requestCreateValidatorB);

        ArrayList<RequestCreateByRequestValidator> requestCreateByRequestValidators = new ArrayList<>();
        requestCreateByRequestValidators.add(requestCreateValidatorC);

        availableRequestService = new AvailableRequestService(requestRepository, accountRequestAuthorizationResourceService,
            requestCreateByAccountValidators, enabledWorkflowValidator, requestCreateByRequestValidators, organisationAccountQueryService);
    }

    @Test
    void getAvailableAccountWorkflows() {
        final AppUser user = AppUser.builder().userId("user").build();
        final long accountId = 1L;
        final AccountType accountType = AccountType.ORGANISATION;
        final QualificationStatus phase3Qualification = QualificationStatus.builder()
                .phase(Phase.PHASE_3)
                .qualified(true)
                .build();
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.accountType(accountType)
        		.qualificationStatuses(List.of(phase3Qualification))
        		.build();
        final RequestCreateValidationResult result = RequestCreateValidationResult.builder().valid(true).build();
        final HashSet<String> actionTypes = new HashSet<>();
        actionTypes.add(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3.name());
        actionTypes.add(RequestCreateActionType.ORGANISATION_ACCOUNT_OPENING_SUBMIT_APPLICATION.name());

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(enabledWorkflowValidator.isWorkflowEnabled(any(RequestType.class))).thenReturn(true);
        when(accountRequestAuthorizationResourceService.findRequestCreateActionsByAccountId(user, accountId))
                .thenReturn(actionTypes);
        when(requestCreateValidatorA.getType()).thenReturn(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3);
        when(requestCreateValidatorA.validateAction(accountId)).thenReturn(result);

        // Invoke
        final Map<RequestCreateActionType, RequestCreateValidationResult> availableWorkflows =
                availableRequestService.getAvailableAccountWorkflows(accountId, user);

        // Verify
        verify(organisationAccountQueryService, times(1)).getAccountById(accountId);
        verify(enabledWorkflowValidator, times(2)).isWorkflowEnabled(any());
        verify(accountRequestAuthorizationResourceService, times(1))
                .findRequestCreateActionsByAccountId(user, accountId);
        verify(requestCreateValidatorA, times(1)).validateAction(accountId);

        assertThat(availableWorkflows).containsExactly(Map.entry(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3, result));
    }
    
    @Test
    void getAvailableAccountWorkflows_exclude_unqualified_phase_actions_but_keep_phase_neutral_actions() {
        final AppUser user = AppUser.builder().userId("user").build();
        final long accountId = 1L;
        final AccountType accountType = AccountType.ORGANISATION;

        // Account is qualified for P4 only
        final QualificationStatus phase4Qualification = QualificationStatus.builder()
                .phase(Phase.PHASE_4)
                .qualified(true)
                .build();

        final OrganisationAccount account = OrganisationAccount.builder()
                .id(accountId)
                .accountType(accountType)
                .qualificationStatuses(List.of(phase4Qualification))
                .build();

        final RequestCreateValidationResult result = RequestCreateValidationResult.builder()
                .valid(true)
                .build();

        final HashSet<String> actionTypes = new HashSet<>();
        actionTypes.add(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3.name());
        actionTypes.add(RequestCreateActionType.ACCOUNT_CLOSURE.name());

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(accountRequestAuthorizationResourceService.findRequestCreateActionsByAccountId(user, accountId))
                .thenReturn(actionTypes);
        when(enabledWorkflowValidator.isWorkflowEnabled(RequestType.NOTIFICATION_OF_COMPLIANCE_P3))
                .thenReturn(true);
        when(enabledWorkflowValidator.isWorkflowEnabled(RequestType.ACCOUNT_CLOSURE))
                .thenReturn(true);
        when(requestCreateValidatorA.getType())
                .thenReturn(RequestCreateActionType.ACCOUNT_CLOSURE);
        when(requestCreateValidatorA.validateAction(accountId))
                .thenReturn(result);

        // Invoke
        final Map<RequestCreateActionType, RequestCreateValidationResult> availableWorkflows =
                availableRequestService.getAvailableAccountWorkflows(accountId, user);

        // Verify
        assertThat(availableWorkflows)
                .containsExactly(
                        Map.entry(
                                RequestCreateActionType.ACCOUNT_CLOSURE,
                                result
                        ))
                .doesNotContainKey(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(organisationAccountQueryService, times(1))
                .getAccountById(accountId);
        verify(accountRequestAuthorizationResourceService, times(1))
                .findRequestCreateActionsByAccountId(user, accountId);
        verify(enabledWorkflowValidator, times(1))
                .isWorkflowEnabled(RequestType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(enabledWorkflowValidator, times(1))
                .isWorkflowEnabled(RequestType.ACCOUNT_CLOSURE);
        verify(requestCreateValidatorA, times(1)).validateAction(accountId);
    }

    @Test
    void getAvailableAccountWorkflows_exclude_disallowed_workflows() {
        final AppUser user = AppUser.builder().userId("user").build();
        final long accountId = 1L;
        final AccountType accountType = AccountType.ORGANISATION;
        final OrganisationAccount account = OrganisationAccount.builder().id(accountId).accountType(accountType).build();
        final HashSet<String> actionTypes = new HashSet<>();
        actionTypes.add(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3.name());
        actionTypes.add(RequestCreateActionType.ORGANISATION_ACCOUNT_OPENING_SUBMIT_APPLICATION.name());

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(enabledWorkflowValidator.isWorkflowEnabled(RequestType.NOTIFICATION_OF_COMPLIANCE_P3)).thenReturn(false);
        when(enabledWorkflowValidator.isWorkflowEnabled(RequestType.ORGANISATION_ACCOUNT_OPENING)).thenReturn(true);
        when(accountRequestAuthorizationResourceService.findRequestCreateActionsByAccountId(user, accountId))
                .thenReturn(actionTypes);

        // Invoke
        final Map<RequestCreateActionType, RequestCreateValidationResult> availableWorkflows =
                availableRequestService.getAvailableAccountWorkflows(accountId, user);

        // Verify
        verify(organisationAccountQueryService, times(1)).getAccountById(accountId);
        verify(enabledWorkflowValidator, times(2)).isWorkflowEnabled(any());
        verify(accountRequestAuthorizationResourceService, times(1))
                .findRequestCreateActionsByAccountId(user, accountId);
        verify(requestCreateValidatorA, never()).validateAction(anyLong());

        assertThat(availableWorkflows).isEmpty();
    }

    @Test
    void getAvailableRequestWorkflows() {
        final AppUser user = AppUser.builder().userId("user").build();
        final long accountId = 1L;
        final String requestId = "NOC000001-P3";
        final AccountType accountType = AccountType.ORGANISATION;
        final QualificationStatus phase3Qualification = QualificationStatus.builder()
                .phase(Phase.PHASE_3)
                .qualified(true)
                .build();
        final OrganisationAccount account = OrganisationAccount.builder()
        		.id(accountId)
        		.accountType(accountType)
        		.qualificationStatuses(List.of(phase3Qualification))
        		.build();
        final Request request = Request.builder().accountId(accountId).build();
        final HashSet<String> actionTypes = new HashSet<>();
        actionTypes.add(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3.name());

        final ReportRelatedRequestCreateActionPayload payload = ReportRelatedRequestCreateActionPayload.builder()
                .payloadType(RequestCreateActionPayloadType.REPORT_RELATED_REQUEST_CREATE_ACTION_PAYLOAD)
                .requestId(requestId)
                .build();
        final RequestCreateValidationResult result = RequestCreateValidationResult.builder().valid(true).build();

        when(requestRepository.findById(requestId)).thenReturn(Optional.of(request));
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(accountRequestAuthorizationResourceService.findRequestCreateActionsByAccountId(user, accountId))
                .thenReturn(actionTypes);
        when(enabledWorkflowValidator.isWorkflowEnabled(RequestType.NOTIFICATION_OF_COMPLIANCE_P3)).thenReturn(true);
        when(requestCreateValidatorC.getType()).thenReturn(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3);
        when(requestCreateValidatorC.validateAction(accountId, payload, user)).thenReturn(result);

        // Invoke
        final Map<RequestCreateActionType, RequestCreateValidationResult> availableWorkflows =
                availableRequestService.getAvailableRequestWorkflows(requestId, user);

        // Verify
        assertThat(availableWorkflows).containsExactly(Map.entry(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3, result));
        verify(requestRepository, times(1)).findById(requestId);
        verify(organisationAccountQueryService, times(1)).getAccountById(accountId);
        verify(accountRequestAuthorizationResourceService, times(1))
                .findRequestCreateActionsByAccountId(user, accountId);
        verify(enabledWorkflowValidator, times(1))
                .isWorkflowEnabled(RequestType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(requestCreateValidatorC, times(1)).getType();
    }

    private static class TestRequestCreateValidatorA implements RequestCreateByAccountValidator {

        @Override
        public RequestCreateValidationResult validateAction(Long accountId) {
            return null;
        }

        @Override
        public RequestCreateActionType getType() {
            return null;
        }
    }

    private static class TestRequestCreateValidatorB implements RequestCreateByAccountValidator {

        @Override
        public RequestCreateValidationResult validateAction(Long accountId) {
            return null;
        }

        @Override
        public RequestCreateActionType getType() {
            return null;
        }
    }

    private static class TestRequestCreateValidatorC implements RequestCreateByRequestValidator<ReportRelatedRequestCreateActionPayload> {

        @Override
        public RequestCreateValidationResult validateAction(Long accountId, ReportRelatedRequestCreateActionPayload payload, AppUser appUser) {
            return null;
        }

        @Override
        public RequestCreateActionType getType() {
            return null;
        }
    }
}
