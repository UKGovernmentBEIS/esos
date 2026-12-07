package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.service.TerminateWorkflowsService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.utils.QualificationStatusChangeUtils;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateQualificationStatusChangeService {
	
	private final RequestService requestService;
	private final RequestQueryService requestQueryService;
	private final TerminateWorkflowsService terminateWorkflowsService;

	public void handleQualificationStatusChanges(String requestId) {
		Request request = requestService.findRequestById(requestId);
        OrganisationAccountUpdateRequestPayload requestPayload = (OrganisationAccountUpdateRequestPayload) request.getPayload();
        
        OrganisationAccountPayload originalDetails = requestPayload.getOriginalDetails();
		OrganisationAccountPayload updatedDetails = requestPayload.getUpdatedDetails();
		
		Set<Phase> changedToTrue = QualificationStatusChangeUtils
				.getChangedQualificationPhases(originalDetails, updatedDetails, true);
        Set<Phase> changedToFalse = QualificationStatusChangeUtils
        		.getChangedQualificationPhases(originalDetails, updatedDetails, false);
        
        // No -> Yes: Revert any withdrawn workflows to completed
        if (!changedToTrue.isEmpty()) {
        	setWithdrawnWorkflowsToCompleted(request.getAccountId(), changedToTrue);
        }
        
        // Yes -> No: Withdraw/Discontinue any completed/in-progress workflows
        if (!changedToFalse.isEmpty()) {
        	terminateWorkflowsService.terminateWorkflowsByAccountIdAndPhaseIn(request.getAccountId(), changedToFalse);
        }
	}

	private void setWithdrawnWorkflowsToCompleted(Long accountId, Set<Phase> phases) {
		List<Request> withdrawnRequests = requestQueryService.findRequestsByAccountAndStatus(accountId, RequestStatus.WITHDRAWN).stream()
        		.filter(req -> phases.contains(req.getType().getPhase()))
        		.toList();

		withdrawnRequests.forEach(req -> {
			req.setStatus(RequestStatus.COMPLETED);
			requestService.addActionToRequest(req, null, RequestActionType.REQUEST_WITHDRAWN_REVERTED, null);
		});
	}
}
