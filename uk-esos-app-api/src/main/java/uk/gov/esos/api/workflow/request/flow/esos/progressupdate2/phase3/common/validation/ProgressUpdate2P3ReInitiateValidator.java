package uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase3.common.validation;

import org.springframework.stereotype.Service;
import uk.gov.esos.api.account.domain.enumeration.AccountStatus;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.authorization.rules.services.resource.AccountAuthorizationResourceService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.dto.RequestDetailsDTO;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestCreateRequestTypeValidationResult;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestCreateValidatorService;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.config.PhaseWorkflowClosureConfig;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.common.validation.RequestCreateProgressUpdate2RelatedValidator;

import java.time.LocalDate;
import java.util.Set;

@Service
public class ProgressUpdate2P3ReInitiateValidator extends RequestCreateProgressUpdate2RelatedValidator {

	private final PhaseWorkflowClosureConfig phaseWorkflowClosureConfig;
	
    public ProgressUpdate2P3ReInitiateValidator(final RequestCreateValidatorService requestCreateValidatorService, 
    		final AccountAuthorizationResourceService accountAuthorizationResourceService, 
    		final RequestQueryService requestQueryService,
    		final OrganisationAccountQueryService organisationAccountQueryService,
    		final PhaseWorkflowClosureConfig phaseWorkflowClosureConfig) {
        super(requestCreateValidatorService, accountAuthorizationResourceService, requestQueryService, organisationAccountQueryService);
        this.phaseWorkflowClosureConfig = phaseWorkflowClosureConfig;
    }

    @Override
    protected RequestCreateRequestTypeValidationResult validateRequestType(Long accountId, RequestDetailsDTO requestDetailsDTO) {
    	if (!LocalDate.now().isBefore(phaseWorkflowClosureConfig.getPhase3TriggerDate())) {
    		return RequestCreateRequestTypeValidationResult.builder()
					.valid(false)
					.build();
    	}
    	
        final RequestCreateRequestTypeValidationResult result = RequestCreateRequestTypeValidationResult.builder().valid(true).build();
        if (requestDetailsDTO.getRequestStatus() != RequestStatus.COMPLETED) {
            result.setValid(false);
            result.setReportedRequestTypes(Set.of(RequestType.PROGRESS_UPDATE_2_P3));
        }
            return result;
    }

    @Override
    protected Set<AccountStatus> getApplicableAccountStatuses() {
        return Set.of(OrganisationAccountStatus.LIVE);    }

    @Override
    protected RequestType getReferableRequestType() {
        return RequestType.PROGRESS_UPDATE_2_P3;    }

    @Override
    public RequestCreateActionType getType() {
        return RequestCreateActionType.RE_INITIATE_PROGRESS_UPDATE_2_P3;    
    }
    
    @Override
    protected Phase getApplicablePhase() {
        return Phase.PHASE_3;
    }
}
