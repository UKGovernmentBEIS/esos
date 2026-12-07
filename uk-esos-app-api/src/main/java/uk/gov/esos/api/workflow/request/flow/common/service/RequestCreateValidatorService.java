package uk.gov.esos.api.workflow.request.flow.common.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateAccountStatusValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateRequestTypeValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestCreateValidatorService {

    private final RequestQueryService requestQueryService;

	public RequestCreateValidationResult validate(final OrganisationAccount account,
            final Set<AccountStatus> applicableAccountStatuses,
            final Set<RequestType> mutuallyExclusiveRequests,
            final Phase applicablePhase) {
		final RequestCreateValidationResult validationResult = RequestCreateValidationResult.builder().valid(true)
				.build();
		
		final RequestCreateAccountStatusValidationResult validationAccountStatusesResult = validateAccountStatuses(
				account, applicableAccountStatuses);
		if(!validationAccountStatusesResult.isValid()) {
			validationResult.setValid(false);
			validationResult.setApplicableAccountStatuses(applicableAccountStatuses);
			validationResult.setReportedAccountStatus(validationAccountStatusesResult.getReportedAccountStatus());
		}
		
		final RequestCreateRequestTypeValidationResult validationConflictingRequestsTypesResult = validateConflictingRequestTypes(
				account.getId(), mutuallyExclusiveRequests);
		if(!validationConflictingRequestsTypesResult.isValid()) {
			validationResult.setValid(false);
			validationResult.setBlockingRequestTypes(validationConflictingRequestsTypesResult.getReportedRequestTypes());
		}
		
		if (!isQualifiedForPhase(account, applicablePhase)) {
            validationResult.setValid(false);
        }
		
		return validationResult;
	}
    
	public RequestCreateAccountStatusValidationResult validateAccountStatuses(final OrganisationAccount account,
			Set<AccountStatus> applicableAccountStatuses) {
		final RequestCreateAccountStatusValidationResult validationResult = RequestCreateAccountStatusValidationResult.builder().valid(true)
				.build();
		final AccountStatus accountStatus = account.getStatus();

		final boolean validAccountStatus = applicableAccountStatuses.isEmpty()
				|| applicableAccountStatuses.contains(accountStatus);
		if (!validAccountStatus) {
			validationResult.setValid(false);
			validationResult.setReportedAccountStatus(accountStatus);
		}

		return validationResult;
	}
	
	public RequestCreateRequestTypeValidationResult validateConflictingRequestTypes(final Long accountId,
			Set<RequestType> mutuallyExclusiveRequestsTypes) {
		final RequestCreateRequestTypeValidationResult validationResult = RequestCreateRequestTypeValidationResult.builder().valid(true)
				.build();

		if (!mutuallyExclusiveRequestsTypes.isEmpty()) {
			final List<Request> inProgressRequests = requestQueryService.findRequestsByAccountAndStatus(accountId, RequestStatus.IN_PROGRESS);
			final Set<RequestType> conflictingRequests = inProgressRequests.stream().map(Request::getType)
					.filter(mutuallyExclusiveRequestsTypes::contains).collect(Collectors.toSet());

			if (!conflictingRequests.isEmpty()) {
				validationResult.setValid(false);
				validationResult.setReportedRequestTypes(conflictingRequests);
			}
		}

		return validationResult;
	}
	
	public boolean isQualifiedForPhase(final OrganisationAccount account, final Phase applicablePhase) {
        return applicablePhase == null || account.isQualifiedForPhase(applicablePhase);
    }
}
