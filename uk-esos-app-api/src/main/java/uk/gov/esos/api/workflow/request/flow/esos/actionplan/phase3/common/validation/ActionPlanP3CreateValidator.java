package uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase3.common.validation;

import org.springframework.stereotype.Service;
import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflowperiod.service.WorkFlowValidPeriodService;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateAccountRelatedValidator;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;

import java.util.HashSet;
import java.util.Set;

@Service
public class ActionPlanP3CreateValidator extends RequestCreateAccountRelatedValidator {

    private final RequestQueryService requestQueryService;
    private final WorkFlowValidPeriodService workFlowValidPeriodService;

    public ActionPlanP3CreateValidator(final RequestCreateValidatorService requestCreateValidatorService,
    		                           final OrganisationAccountQueryService organisationAccountQueryService,
                                       final RequestQueryService requestQueryService, 
                                       final WorkFlowValidPeriodService workFlowValidPeriodService) {
        super(requestCreateValidatorService, organisationAccountQueryService);
        this.requestQueryService = requestQueryService;
        this.workFlowValidPeriodService = workFlowValidPeriodService;
    }

    @Override
    public RequestCreateValidationResult validateAction(final Long accountId) {
    	
    	if(!workFlowValidPeriodService.isValidStartDate(RequestType.ACTION_PLAN_P3)
    			|| requestQueryService.existsRequestByAccountAndTypeAndStatus(
    					accountId, RequestType.ACTION_PLAN_P3, RequestStatus.CLOSED)) {
            return RequestCreateValidationResult.builder()
                    .valid(false)
                    .build();
        }
    	
        if(requestQueryService.existsRequestByAccountAndTypeAndStatusIn(accountId, RequestType.ACTION_PLAN_P3, 
        		Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))) {
            return RequestCreateValidationResult.builder()
                    .valid(false)
                    .blockingRequestTypes(Set.of(RequestType.ACTION_PLAN_P3))
                    .build();
        }

        Set<RequestType> blockingRequestTypes = new HashSet<>();

        if (requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_1_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))) {
            blockingRequestTypes.add(RequestType.PROGRESS_UPDATE_1_P3);
        }

        if (requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
        		accountId, RequestType.PROGRESS_UPDATE_2_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))) {
            blockingRequestTypes.add(RequestType.PROGRESS_UPDATE_2_P3);
        }

        if (!blockingRequestTypes.isEmpty()) {
            return RequestCreateValidationResult.builder()
                    .valid(false)
                    .blockingRequestTypes(blockingRequestTypes)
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
        return RequestCreateActionType.ACTION_PLAN_P3;
    }
    
    @Override
    protected Phase getApplicablePhase() {
        return Phase.PHASE_3;
    }
}
