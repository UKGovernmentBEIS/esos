package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.validation;

import org.springframework.stereotype.Service;
import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateAccountRelatedValidator;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;

import java.util.Set;

@Service
public class OrganisationAccountUpdateCreateValidator extends RequestCreateAccountRelatedValidator {

    private final OrganisationAccountUpdateCreateValidationService organisationAccountUpdateCreateValidationService;

    public OrganisationAccountUpdateCreateValidator(RequestCreateValidatorService requestCreateValidatorService,
                                                    OrganisationAccountQueryService organisationAccountQueryService,
                                                    OrganisationAccountUpdateCreateValidationService organisationAccountUpdateCreateValidationService) {
        super(requestCreateValidatorService, organisationAccountQueryService);
        this.organisationAccountUpdateCreateValidationService = organisationAccountUpdateCreateValidationService;
    }

    @Override
    public RequestCreateValidationResult validateAction(final Long accountId) {
        organisationAccountUpdateCreateValidationService.validateDailyLimit(accountId);
        return super.validateAction(accountId);
    }

    @Override
    protected Set<AccountStatus> getApplicableAccountStatuses() {
        return Set.of(OrganisationAccountStatus.LIVE);
    }

    @Override
    protected Set<RequestType> getMutuallyExclusiveRequests() {
        return Set.of(RequestType.ORGANISATION_ACCOUNT_UPDATE);
    }

    @Override
    public RequestCreateActionType getType() {
        return RequestCreateActionType.ORGANISATION_ACCOUNT_UPDATE;
    }
}
