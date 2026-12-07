package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestMetadataType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.config.PhaseWorkflowClosureConfig;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureInitiateService {

	private final StartProcessRequestService startProcessRequestService;
	private final RequestQueryService requestQueryService;
	private final PhaseWorkflowClosureConfig phaseWorkflowClosureConfig;
	
	public boolean isValidDate() {
		LocalDate currentDate = LocalDate.now();
        return currentDate.equals(phaseWorkflowClosureConfig.getPhase3TriggerDate());
	}

	public void createPhaseWorkflowsClosure() {
		// Validate
        validateCreation();

        // Find all eligible accounts
        Map<Long, PhaseWorkflowsClosureAccountState> accountStates = requestQueryService
        		.findAccountIdsByTypeInAndStatus(Set.of(
        	            RequestType.ACTION_PLAN_P3,
        	            RequestType.PROGRESS_UPDATE_1_P3,
        	            RequestType.PROGRESS_UPDATE_2_P3
        	        ), RequestStatus.IN_PROGRESS)
        		.stream()
        		.collect(Collectors.toMap(
        	            Function.identity(),
        	            accountId -> PhaseWorkflowsClosureAccountState.builder().build()
        	        ));

        // Start process
        startPhaseWorkflowsClosure(accountStates);
		
	}
	
	private void validateCreation() {
		final boolean inProgressExist = requestQueryService.existByRequestTypeAndRequestStatusAndCompetentAuthority(
                RequestType.PHASE_WORKFLOWS_CLOSURE, RequestStatus.IN_PROGRESS, CompetentAuthorityEnum.ENGLAND);

        if(inProgressExist) {
        	throw new BusinessException(ErrorCode.PHASE_WORKFLOWS_CLOSURE);
        }
    }

    private void startPhaseWorkflowsClosure(Map<Long, PhaseWorkflowsClosureAccountState> accountStates) {
        // Create process
        RequestParams requestParams = RequestParams.builder()
                .type(RequestType.PHASE_WORKFLOWS_CLOSURE)
                .competentAuthority(CompetentAuthorityEnum.ENGLAND)
                .requestMetadata(PhaseWorkflowsClosureRequestMetadata.builder()
                		.type(RequestMetadataType.PHASE_WORKFLOWS_CLOSURE)
						.accountStates(accountStates)
						.build())
                .processVars(Map.of(BpmnProcessConstants.ACCOUNT_IDS, new HashSet<>(accountStates.keySet())))
                .build();

        // Start process
        Request request = startProcessRequestService.startProcess(requestParams);
        
        // Set submission date
        LocalDateTime now = LocalDateTime.now();
        request.setSubmissionDate(now);
    }
}
