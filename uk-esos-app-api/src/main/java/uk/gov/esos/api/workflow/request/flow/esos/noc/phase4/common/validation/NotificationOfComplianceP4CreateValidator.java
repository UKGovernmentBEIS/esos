package uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.common.validation;

import java.util.Set;

import org.springframework.stereotype.Service;

import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateAccountRelatedValidator;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;
import uk.gov.esos.api.workflowperiod.service.WorkFlowValidPeriodService;

@Service
public class NotificationOfComplianceP4CreateValidator extends RequestCreateAccountRelatedValidator {

	private final RequestQueryService requestQueryService;
    private final WorkFlowValidPeriodService workFlowValidPeriodService;

    public NotificationOfComplianceP4CreateValidator(final RequestCreateValidatorService requestCreateValidatorService,
    												 final OrganisationAccountQueryService organisationAccountQueryService,
                                                     final RequestQueryService requestQueryService, 
                                                     final WorkFlowValidPeriodService workFlowValidPeriodService) {
        super(requestCreateValidatorService, organisationAccountQueryService);
        this.requestQueryService = requestQueryService;
        this.workFlowValidPeriodService = workFlowValidPeriodService;
    }

    @Override
    public RequestCreateValidationResult validateAction(final Long accountId) {
    	if (!workFlowValidPeriodService.isValidStartDate(RequestType.NOTIFICATION_OF_COMPLIANCE_P4)
    			|| requestQueryService.existsRequestByAccountAndTypeAndStatus(
    					accountId, RequestType.NOTIFICATION_OF_COMPLIANCE_P4, RequestStatus.CLOSED)) {
            return RequestCreateValidationResult.builder()
                    .valid(false)
                    .build();
        }
    	
        if(requestQueryService.existsRequestByAccountAndType(accountId, RequestType.NOTIFICATION_OF_COMPLIANCE_P4)) {
            return RequestCreateValidationResult.builder()
                    .valid(false)
                    .blockingRequestTypes(Set.of(RequestType.NOTIFICATION_OF_COMPLIANCE_P4))
                    .build();
        }

        return super.validateAction(accountId);
    }

    @Override
    protected Set<AccountStatus> getApplicableAccountStatuses() {
        return Set.of(OrganisationAccountStatus.LIVE);
    }

    @Override
    protected Set<RequestType> getMutuallyExclusiveRequests() {
        return Set.of();
    }

    @Override
    public RequestCreateActionType getType() {
        return RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P4;
    }
    
    @Override
    protected Phase getApplicablePhase() {
        return Phase.PHASE_4;
    }
}
