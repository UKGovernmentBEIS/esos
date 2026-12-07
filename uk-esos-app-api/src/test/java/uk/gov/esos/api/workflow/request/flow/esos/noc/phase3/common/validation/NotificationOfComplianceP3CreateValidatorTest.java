package uk.gov.esos.api.workflow.request.flow.esos.noc.phase3.common.validation;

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
class NotificationOfComplianceP3CreateValidatorTest {

    @InjectMocks
    private NotificationOfComplianceP3CreateValidator validator;

    @Mock
    private RequestCreateValidatorService requestCreateValidatorService;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private WorkFlowValidPeriodService workFlowValidPeriodService;
    
    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;

    @Test
    void validateAction() {
        final long accountId = 1L;
        final OrganisationAccount account = OrganisationAccount.builder()
                .id(accountId)
                .build();

        final RequestCreateValidationResult validationResult =
                RequestCreateValidationResult.builder()
                        .valid(true)
                        .build();

        when(workFlowValidPeriodService.isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P3)).thenReturn(true);
        when(requestQueryService.existsRequestByAccountAndTypeAndStatus(
        		accountId, RequestType.NOTIFICATION_OF_COMPLIANCE_P3, RequestStatus.CLOSED)).thenReturn(false);
        when(requestQueryService
                .existsRequestByAccountAndType(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3))
                .thenReturn(false);
        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        when(requestCreateValidatorService.validate(
                account,
                Set.of(OrganisationAccountStatus.LIVE),
                Set.of(),
                Phase.PHASE_3))
                .thenReturn(validationResult);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId);

        // Verify
        assertThat(result).isEqualTo(validationResult);
        verify(workFlowValidPeriodService, times(1)).isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(requestQueryService, times(1))
                .existsRequestByAccountAndTypeAndStatus(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                        RequestStatus.CLOSED);
        verify(requestQueryService, times(1))
                .existsRequestByAccountAndType(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(requestCreateValidatorService, times(1))
                .validate(
                        account,
                        Set.of(OrganisationAccountStatus.LIVE),
                        Set.of(),
                        Phase.PHASE_3);
    }

    @Test
    void validateAction_not_valid_when_closed_request_exists() {
        final long accountId = 1L;

        final RequestCreateValidationResult validationResult =
                RequestCreateValidationResult.builder()
                        .valid(false)
                        .build();

        when(workFlowValidPeriodService.isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P3)).thenReturn(true);
        when(requestQueryService
                .existsRequestByAccountAndTypeAndStatus(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                        RequestStatus.CLOSED))
                .thenReturn(true);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId);

        // Verify
        assertThat(result).isEqualTo(validationResult);
        verify(workFlowValidPeriodService, times(1)).isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(requestQueryService, times(1))
                .existsRequestByAccountAndTypeAndStatus(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                        RequestStatus.CLOSED);
        verify(requestQueryService, never()).existsRequestByAccountAndType(anyLong(), any(RequestType.class));
        verify(requestCreateValidatorService, never())
                .validate(any(OrganisationAccount.class), anySet(), anySet(), any(Phase.class));
    }

    @Test
    void validateAction_not_valid_when_request_exists() {
        final long accountId = 1L;

        final RequestCreateValidationResult validationResult =
                RequestCreateValidationResult.builder()
                        .valid(false)
                        .blockingRequestTypes(
                                Set.of(RequestType.NOTIFICATION_OF_COMPLIANCE_P3))
                        .build();

        when(workFlowValidPeriodService
                .isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P3))
                .thenReturn(true);
        when(requestQueryService
                .existsRequestByAccountAndTypeAndStatus(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                        RequestStatus.CLOSED))
                .thenReturn(false);
        when(requestQueryService
                .existsRequestByAccountAndType(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3))
                .thenReturn(true);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId);

        // Verify
        assertThat(result).isEqualTo(validationResult);
        verify(requestQueryService, times(1))
                .existsRequestByAccountAndTypeAndStatus(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                        RequestStatus.CLOSED);
        verify(requestQueryService, times(1))
                .existsRequestByAccountAndType(
                        accountId,
                        RequestType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(requestCreateValidatorService, never())
                .validate(any(OrganisationAccount.class), anySet(), anySet(), any(Phase.class));
    }

    @Test
    void validateAction_not_valid_when_invalid_start_date() {
        final long accountId = 1L;

        when(workFlowValidPeriodService.isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P3)).thenReturn(false);

        // Invoke
        RequestCreateValidationResult result = validator.validateAction(accountId);

        // Verify
        assertThat(result).isEqualTo(RequestCreateValidationResult.builder().valid(false).build());

        verify(workFlowValidPeriodService, times(1)).isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P3);
        verify(requestQueryService, never()).existsRequestByAccountAndTypeAndStatus(
        		anyLong(),any(RequestType.class),any(RequestStatus.class));
        verify(requestQueryService, never()).existsRequestByAccountAndType(anyLong(), any(RequestType.class));
        verify(requestCreateValidatorService, never())
                .validate(any(OrganisationAccount.class), anySet(), anySet(), any(Phase.class));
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
        assertThat(validator.getType()).isEqualTo(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P3);
    }

    @Test
    void getApplicablePhase() {
        assertThat(validator.getApplicablePhase()).isEqualTo(Phase.PHASE_3);
    }
}
