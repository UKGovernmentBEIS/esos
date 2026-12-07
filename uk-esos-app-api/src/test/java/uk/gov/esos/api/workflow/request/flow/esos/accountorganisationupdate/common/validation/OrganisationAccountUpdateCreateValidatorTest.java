package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateCreateValidatorTest {

    private static final Long ACCOUNT_ID = 15L;

    @Mock
    private RequestQueryService requestQueryService;
    
    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;

    @Mock
    private OrganisationAccountUpdateCreateValidationService organisationAccountUpdateCreateValidationService;

    private OrganisationAccountUpdateCreateValidator validator;

    @BeforeEach
    void setUp() {
        final RequestCreateValidatorService requestCreateValidatorService = new RequestCreateValidatorService(requestQueryService);
        validator = new OrganisationAccountUpdateCreateValidator(requestCreateValidatorService, organisationAccountQueryService,
                organisationAccountUpdateCreateValidationService);
    }

    @Test
    void getApplicableAccountStatuses() {
        assertThat(validator.getApplicableAccountStatuses()).containsExactly(OrganisationAccountStatus.LIVE);
    }

    @Test
    void getMutuallyExclusiveRequests() {
        assertThat(validator.getMutuallyExclusiveRequests()).containsExactly(RequestType.ORGANISATION_ACCOUNT_UPDATE);
    }

    @Test
    void getType() {
        assertThat(validator.getType()).isEqualTo(RequestCreateActionType.ORGANISATION_ACCOUNT_UPDATE);
    }

    @Test
    void validateAction_blockedWhenAnotherUpdateInProgress() {
    	final OrganisationAccount account = OrganisationAccount.builder()
				.id(ACCOUNT_ID)
				.status(OrganisationAccountStatus.LIVE)
				.build();
    	
        when(organisationAccountQueryService.getAccountById(ACCOUNT_ID)).thenReturn(account);
        when(requestQueryService.findRequestsByAccountAndStatus(ACCOUNT_ID, RequestStatus.IN_PROGRESS)).thenReturn(
                List.of(Request.builder().type(RequestType.ORGANISATION_ACCOUNT_UPDATE).build())
        );

        RequestCreateValidationResult result = validator.validateAction(ACCOUNT_ID);

        assertThat(result.isValid()).isFalse();
    }

    @Test
    void validateAction_notBlockedWhenNoUpdateInProgress() {
    	final OrganisationAccount account = OrganisationAccount.builder()
				.id(ACCOUNT_ID)
				.status(OrganisationAccountStatus.LIVE)
				.build();
    	
        when(organisationAccountQueryService.getAccountById(ACCOUNT_ID)).thenReturn(account);
        when(requestQueryService.findRequestsByAccountAndStatus(ACCOUNT_ID, RequestStatus.IN_PROGRESS)).thenReturn(List.of());

        RequestCreateValidationResult result = validator.validateAction(ACCOUNT_ID);

        assertThat(result.isValid()).isTrue();
        verify(organisationAccountUpdateCreateValidationService, times(1)).validateDailyLimit(ACCOUNT_ID);
    }

    @Test
    void validateAction_dailyLimitReached() {
        doThrow(new BusinessException(ErrorCode.ORGANISATION_ACCOUNT_UPDATE_DAILY_LIMIT_REACHED))
                .when(organisationAccountUpdateCreateValidationService).validateDailyLimit(ACCOUNT_ID);

        BusinessException businessException = assertThrows(BusinessException.class,
                () -> validator.validateAction(ACCOUNT_ID));

        assertThat(businessException.getErrorCode()).isEqualTo(ErrorCode.ORGANISATION_ACCOUNT_UPDATE_DAILY_LIMIT_REACHED);
        verifyNoInteractions(organisationAccountQueryService, requestQueryService);
    }

    @Test
    void validateAction_notBlockedByAnUnrelatedInProgressWorkflow() {
    	final OrganisationAccount account = OrganisationAccount.builder()
				.id(ACCOUNT_ID)
				.status(OrganisationAccountStatus.LIVE)
				.build();
    	
        when(organisationAccountQueryService.getAccountById(ACCOUNT_ID)).thenReturn(account);
        when(requestQueryService.findRequestsByAccountAndStatus(ACCOUNT_ID, RequestStatus.IN_PROGRESS)).thenReturn(
                List.of(Request.builder().type(RequestType.ACTION_PLAN_P3).build())
        );

        RequestCreateValidationResult result = validator.validateAction(ACCOUNT_ID);

        assertThat(result.isValid()).isTrue();
    }

    @Test
    void validateAction_blockedWhenAccountNotLive() {
    	final OrganisationAccount account = OrganisationAccount.builder()
				.id(ACCOUNT_ID)
				.status(OrganisationAccountStatus.CLOSED)
				.build();
    	
        when(organisationAccountQueryService.getAccountById(ACCOUNT_ID)).thenReturn(account);

        RequestCreateValidationResult result = validator.validateAction(ACCOUNT_ID);

        assertThat(result.isValid()).isFalse();
    }
}
