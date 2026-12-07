package uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.common.validation;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.authorization.rules.domain.Scope;
import uk.gov.esos.api.authorization.rules.services.resource.AccountAuthorizationResourceService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.dto.RequestDetailsDTO;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.ReportRelatedRequestCreateActionPayload;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateAccountStatusValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateRequestTypeValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateByRequestValidator;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;

import java.util.Set;

@RequiredArgsConstructor
public abstract class RequestCreateProgressUpdate2RelatedValidator implements RequestCreateByRequestValidator<ReportRelatedRequestCreateActionPayload> {

    private final RequestCreateValidatorService requestCreateValidatorService;
    protected final AccountAuthorizationResourceService accountAuthorizationResourceService;
    protected final RequestQueryService requestQueryService;
    private final OrganisationAccountQueryService organisationAccountQueryService;

    @Override
    public RequestCreateValidationResult validateAction(final Long accountId, ReportRelatedRequestCreateActionPayload payload, AppUser appUser) {
    	final OrganisationAccount account = organisationAccountQueryService.getAccountById(accountId);
    	RequestDetailsDTO requestDetailsDTO = requestQueryService
                .findRequestDetailsByIdAndAccountId(payload.getRequestId(), accountId);

        final RequestCreateValidationResult overallValidationResult = RequestCreateValidationResult.builder().valid(true).build();

        if (requestDetailsDTO.getRequestType() != this.getReferableRequestType()) {
            overallValidationResult.setValid(false);
            overallValidationResult.setBlockingRequestTypes(Set.of(requestDetailsDTO.getRequestType()));
        }

        if (!accountAuthorizationResourceService.hasUserScopeToAccountAndResourceSubType(appUser, accountId,
                Scope.REQUEST_CREATE, RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_2_P3.name())
        		|| !requestCreateValidatorService.isQualifiedForPhase(account, this.getApplicablePhase())) {
            overallValidationResult.setValid(false);
            return overallValidationResult;
        }

        RequestCreateAccountStatusValidationResult accountStatusValidationResult = requestCreateValidatorService
                .validateAccountStatuses(account, this.getApplicableAccountStatuses());

        if (!accountStatusValidationResult.isValid()) {
            overallValidationResult.setValid(false);
            overallValidationResult.setReportedAccountStatus(accountStatusValidationResult.getReportedAccountStatus());
            overallValidationResult.setApplicableAccountStatuses(this.getApplicableAccountStatuses());
        }

        RequestCreateRequestTypeValidationResult requestTypeValidationResult = this.validateRequestType(accountId, requestDetailsDTO);

        if (!requestTypeValidationResult.isValid()) {
            overallValidationResult.setValid(false);
            overallValidationResult.setBlockingRequestTypes(requestTypeValidationResult.getReportedRequestTypes());
        }

        return overallValidationResult;
    }

    protected abstract RequestCreateRequestTypeValidationResult validateRequestType(Long accountId, RequestDetailsDTO requestDetailsDTO);

    protected abstract Set<AccountStatus> getApplicableAccountStatuses();

    protected abstract RequestType getReferableRequestType();
    
    protected abstract Phase getApplicablePhase();
}
