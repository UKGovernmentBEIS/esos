package uk.gov.esos.api.workflow.request.flow.common.service;


import java.util.Set;
import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;

@RequiredArgsConstructor
public abstract class RequestCreateAccountRelatedValidator implements RequestCreateByAccountValidator {

    private final RequestCreateValidatorService requestCreateValidatorService;
    private final OrganisationAccountQueryService organisationAccountQueryService;

    @Override
    public RequestCreateValidationResult validateAction(final Long accountId) {
    	final OrganisationAccount account = organisationAccountQueryService.getAccountById(accountId);
    	
        return requestCreateValidatorService.validate(
        		account, 
        		this.getApplicableAccountStatuses(), 
        		this.getMutuallyExclusiveRequests(), 
        		this.getApplicablePhase());
    }

    protected abstract Set<AccountStatus> getApplicableAccountStatuses();

    protected abstract Set<RequestType> getMutuallyExclusiveRequests();
    
    protected Phase getApplicablePhase() {
        return null;
    }
}
