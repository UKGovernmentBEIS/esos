package uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase3.common.validation;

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

import java.util.Set;

@Service
public class ProgressUpdate2P3CreateValidator extends RequestCreateAccountRelatedValidator {

    private final RequestQueryService requestQueryService;

    private final WorkFlowValidPeriodService workFlowValidPeriodService;

    public ProgressUpdate2P3CreateValidator(final RequestCreateValidatorService requestCreateValidatorService,
    		                                final OrganisationAccountQueryService organisationAccountQueryService,
                                            final RequestQueryService requestQueryService, 
                                            final WorkFlowValidPeriodService workFlowValidPeriodService) {
        super(requestCreateValidatorService, organisationAccountQueryService);
        this.requestQueryService = requestQueryService;
        this.workFlowValidPeriodService = workFlowValidPeriodService;
    }

    @Override
    public RequestCreateValidationResult validateAction(final Long accountId) {

    	if (!workFlowValidPeriodService.isValidStartDate(RequestType.PROGRESS_UPDATE_2_P3)
    			|| requestQueryService.existsRequestByAccountAndTypeAndStatus(
    					accountId, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CLOSED)) {
            return RequestCreateValidationResult.builder()
                    .valid(false)
                    .build();
        }
    	
        RequestCreateValidationResult validationResult = super.validateAction(accountId);

        if(validationResult.isValid()) {
            if (requestQueryService.existsRequestByAccountAndTypeAndStatusIn(accountId, RequestType.PROGRESS_UPDATE_2_P3, 
            		Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))) {
                return RequestCreateValidationResult.builder()
                        .valid(false)
                        .blockingRequestTypes(Set.of(RequestType.PROGRESS_UPDATE_2_P3))
                        .build();
            }
            
            if(requestQueryService.existsRequestByAccountAndTypeAndStatus(accountId, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS)){
                return RequestCreateValidationResult.builder()
                        .valid(false)
                        .prerequisiteRequestTypes(Set.of(RequestType.ACTION_PLAN_P3))
                        .build();
            }

            if (hasPrerequisites(accountId)) {
                return RequestCreateValidationResult.builder()
                        .valid(false)
                        .prerequisiteRequestTypes(Set.of(RequestType.PROGRESS_UPDATE_1_P3))
                        .build();
            }

            if((!requestQueryService.existsRequestByAccountAndType(accountId, RequestType.ACTION_PLAN_P3) ||
                    requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
                    		accountId, RequestType.ACTION_PLAN_P3, Set.of(RequestStatus.CANCELLED, RequestStatus.DISCONTINUED)))
            	&& !requestQueryService.existsRequestByAccountAndTypeAndStatusIn(
            		accountId, RequestType.PROGRESS_UPDATE_1_P3, Set.of(RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED))){
                return RequestCreateValidationResult.builder()
                        .valid(true)
                        .prerequisiteRequestTypes(Set.of(RequestType.ACTION_PLAN_P3))
                        .build();
            }
        }

        return validationResult;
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
        return RequestCreateActionType.PROGRESS_UPDATE_2_P3;
    }
    
    @Override
    protected Phase getApplicablePhase() {
        return Phase.PHASE_3;
    }

    private boolean hasPrerequisites(Long accountId) {
        return requestQueryService.existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS) ||
                (requestQueryService.existsRequestByAccountAndTypeAndStatus(accountId, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED) &&
                        !requestQueryService.existsRequestByAccountAndTypeAndStatus(accountId, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.COMPLETED));
    }
}
