package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestMetadataType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.domain.PhaseWorkflowsClosureAccountProcessingRequestMetadata;

@Service
@RequiredArgsConstructor
public class PhaseWorkflowsClosureAccountProcessingCreateRequestService {
	
	private final RequestService requestService;
    private final StartProcessRequestService startProcessRequestService;

    @Transactional
    public void createRequest(Long accountId, String parentRequestId, String parentRequestBusinessKey) {
    	
		final Request parentRequest = requestService.findRequestById(parentRequestId);
		PhaseWorkflowsClosureRequestMetadata metadata = (PhaseWorkflowsClosureRequestMetadata) parentRequest.getMetadata();
		PhaseWorkflowsClosureAccountState accountState = metadata.getAccountStates().get(accountId);
        
        final RequestParams requestParams = RequestParams.builder()
                .type(RequestType.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING)
                .accountId(accountId)
                .requestMetadata(PhaseWorkflowsClosureAccountProcessingRequestMetadata.builder()
                        .type(RequestMetadataType.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING)
                        .parentRequestId(parentRequestId)
                        .build())
                .processVars(Map.of(
                        BpmnProcessConstants.ACCOUNT_ID, accountId,
                        BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_REQUEST_BUSINESS_KEY, parentRequestBusinessKey,
                        BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE, accountState
                ))
                .build();

        startProcessRequestService.startProcess(requestParams);
    }
}
