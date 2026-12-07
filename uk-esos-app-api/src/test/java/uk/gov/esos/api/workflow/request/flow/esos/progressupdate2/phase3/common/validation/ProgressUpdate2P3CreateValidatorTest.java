package uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase3.common.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;
import uk.gov.esos.api.workflowperiod.service.WorkFlowValidPeriodService;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressUpdate2P3CreateValidatorTest {

    @InjectMocks
    private ProgressUpdate2P3CreateValidator validator;

    @Mock
    private RequestCreateValidatorService requestCreateValidatorService;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private WorkFlowValidPeriodService workFlowValidPeriodService;
    
    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;

    private final long accountId = 1L;
    private final OrganisationAccount account = OrganisationAccount.builder().id(accountId).build();
    
    @Test
    void validateAction_valid() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndType(accountId, RequestType.ACTION_PLAN_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.ACTION_PLAN_P3, Set.of(RequestStatus.CANCELLED, RequestStatus.DISCONTINUED))).thenReturn(false);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
        		.thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(true).build());
        verify(requestCreateValidatorService, times(1)).validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED);
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatusIn(accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED));
    }

    @Test
    void validateAction_invalid_when_start_date_is_not_valid() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(false);

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false).build());
        verify(workFlowValidPeriodService, times(1)).isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3);
        verify(requestQueryService, never()).existsRequestByAccountAndTypeAndStatus(anyLong(), any(RequestType.class), any(RequestStatus.class));
        verify(requestCreateValidatorService, never()).validate(any(OrganisationAccount.class), anySet(), anySet(), any(Phase.class));
    }

    @Test
    void validateAction_invalid_when_closed_request_exists() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(true);

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false).build());
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED);
        verify(organisationAccountQueryService, never()).getAccountById(anyLong());
        verify(requestCreateValidatorService, never()).validate(any(OrganisationAccount.class), anySet(), anySet(), any(Phase.class));
    }

    @Test
    void validateAction_invalid_when_progress_update_2_already_exists() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(true);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
				.thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false).blockingRequestTypes(Set.of(RequestType.PROGRESS_UPDATE_2_P3)).build());
        verify(requestCreateValidatorService, times(1)).validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED));
    }

    @Test
    void validateAction_invalid_when_action_plan_in_progress() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)).thenReturn(true);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
				.thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false).prerequisiteRequestTypes(Set.of(RequestType.ACTION_PLAN_P3)).build());
        verify(requestCreateValidatorService, times(1)).validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatus(accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS);
    }

    @Test
    void validateAction_invalid_when_progress_update_1_is_in_progress() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS)).thenReturn(true);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
				.thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false).prerequisiteRequestTypes(Set.of(RequestType.PROGRESS_UPDATE_1_P3)).build());
        verify(requestCreateValidatorService, times(1)).validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS);
    }

    @Test
    void validateAction_invalid_when_action_plan_completed_and_progress_update_1_not_completed() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.COMPLETED)).thenReturn(false);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
				.thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false).prerequisiteRequestTypes(Set.of(RequestType.PROGRESS_UPDATE_1_P3)).build());
        verify(requestCreateValidatorService, times(1)).validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatus(accountId, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED);
        verify(requestQueryService, times(1)).existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.COMPLETED);
    }

    @Test
    void validateAction_returns_validation_result_when_all_conditions_are_satisfied() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndType(accountId, RequestType.ACTION_PLAN_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.ACTION_PLAN_P3, Set.of(RequestStatus.CANCELLED, RequestStatus.DISCONTINUED))).thenReturn(false);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
				.thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(true).build());
        verify(requestCreateValidatorService, times(1)).validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
    }
    
    @Test
    void validateAction_valid_with_action_plan_prerequisite_when_action_plan_does_not_exist() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
                accountId, RequestType.PROGRESS_UPDATE_2_P3,
                Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndType(
                accountId, RequestType.ACTION_PLAN_P3)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
                accountId, RequestType.PROGRESS_UPDATE_1_P3,
                Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(
                account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
                .thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder()
                .valid(true)
                .prerequisiteRequestTypes(Set.of(RequestType.ACTION_PLAN_P3))
                .build());
        verify(requestCreateValidatorService, times(1))
                .validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
        verify(requestQueryService, times(1))
                .existsRequestByAccountAndType(accountId, RequestType.ACTION_PLAN_P3);
    }
    
    @Test
    void validateAction_valid_with_action_plan_prerequisite_when_action_plan_is_cancelled_or_discontinued() {
        when(workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
                accountId, RequestType.PROGRESS_UPDATE_2_P3,
                Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
                accountId, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED)).thenReturn(false);
        when(requestQueryService.existsRequestByAccountAndType(
                accountId, RequestType.ACTION_PLAN_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
                accountId, RequestType.ACTION_PLAN_P3,
                Set.of(RequestStatus.CANCELLED, RequestStatus.DISCONTINUED))).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
                accountId, RequestType.PROGRESS_UPDATE_1_P3,
                Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))).thenReturn(false);

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(
                account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3))
                .thenReturn(RequestCreateValidationResult.builder().valid(true).build());

        RequestCreateValidationResult result = validator.validateAction(accountId);

        assertThat(result).isEqualTo(RequestCreateValidationResult.builder()
                .valid(true)
                .prerequisiteRequestTypes(Set.of(RequestType.ACTION_PLAN_P3))
                .build());
        verify(requestCreateValidatorService, times(1))
                .validate(account, Set.of(OrganisationAccountStatus.LIVE), Set.of(), Phase.PHASE_3);
        verify(requestQueryService, times(1))
                .existsRequestByAccountAndTypeAndStatusIn(
                        accountId, RequestType.ACTION_PLAN_P3,
                        Set.of(RequestStatus.CANCELLED, RequestStatus.DISCONTINUED));
    }

    @Test
    void getApplicableAccountStatuses() {
        assertThat(validator.getApplicableAccountStatuses()).containsExactly(OrganisationAccountStatus.LIVE);
    }

    @Test
    void getMutuallyExclusiveRequests() {
        assertThat(validator.getMutuallyExclusiveRequests()).isEmpty();
    }

    @Test
    void getType() {
        assertThat(validator.getType()).isEqualTo(RequestCreateActionType.PROGRESS_UPDATE_2_P3);
    }

    @Test
    void getApplicablePhase() {
        assertThat(validator.getApplicablePhase()).isEqualTo(Phase.PHASE_3);
    }
}