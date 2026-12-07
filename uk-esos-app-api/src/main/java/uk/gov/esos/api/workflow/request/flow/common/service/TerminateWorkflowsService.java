package uk.gov.esos.api.workflow.request.flow.common.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.core.service.RequestService;

@Service
@RequiredArgsConstructor
public class TerminateWorkflowsService {

	private final WorkflowService workflowService;
	private final RequestQueryService requestQueryService;
	private final RequestService requestService;
	
	private static final String TERMINATE_REASON = "Workflow terminated by the system because the qualification status for this phase was changed.";
	private static final String CLOSE_REASON = "Workflow closed by the system because the closure date for this phase has been reached.";
    private static final Set<RequestType> EXCLUDED_WORKFLOWS = Set.of(RequestType.NOTIFICATION_OF_COMPLIANCE_P3, RequestType.NOTIFICATION_OF_COMPLIANCE_P4);
	
	public void terminateWorkflowsByAccountIdAndPhaseIn(Long accountId, Set<Phase> phases) {

		// Withdraw WFs that are completed
		List<Request> completedRequests = findRequestsByAccountAndPhases(accountId, phases, RequestStatus.COMPLETED);

		completedRequests.forEach(req -> {
			req.setStatus(RequestStatus.WITHDRAWN);
			requestService.addActionToRequest(req, null, RequestActionType.REQUEST_WITHDRAWN, null);
		});
		
		// Discontinue WFs that are in progress
		List<Request> inProgressRequests = findRequestsByAccountAndPhases(accountId, phases, RequestStatus.IN_PROGRESS);

        inProgressRequests.forEach(req -> {
        	req.setStatus(RequestStatus.DISCONTINUED);
        	requestService.addActionToRequest(req, null, RequestActionType.REQUEST_DISCONTINUED, null);
        	workflowService.deleteProcessInstance(req.getProcessInstanceId(), TERMINATE_REASON);
        	}
        );
    }
	
	public void closeWorkflowsByAccountIdAndPhaseIn(Long accountId, Set<Phase> phases) {

		// Close WFs that are in progress
		List<Request> inProgressRequests = findRequestsByAccountAndPhases(accountId, phases, RequestStatus.IN_PROGRESS);

        inProgressRequests.forEach(req -> {
        	req.setStatus(RequestStatus.CLOSED);
        	requestService.addActionToRequest(req, null, RequestActionType.REQUEST_CLOSED, null);
        	workflowService.deleteProcessInstance(req.getProcessInstanceId(), CLOSE_REASON);
        	}
        );
    }
	
	private List<Request> findRequestsByAccountAndPhases(Long accountId, Set<Phase> phases, RequestStatus status) {
		
        return requestQueryService
                .findRequestsByAccountAndStatus(accountId, status)
                .stream()
                .filter(request -> request.getType().getPhase() != null 
                		&& phases.contains(request.getType().getPhase()) 
                		&& !EXCLUDED_WORKFLOWS.contains(request.getType()))
                .toList();
    }
}
