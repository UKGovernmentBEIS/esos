package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestTaskService;
import uk.gov.esos.api.workflow.request.flow.common.actionhandler.RequestTaskActionHandler;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain.OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload;

import java.util.List;
import java.util.Map;

import static uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants.APPLICATION_APPROVED;

@Component
@RequiredArgsConstructor
public class OrganisationAccountUpdateSubmitDecisionActionHandler implements
        RequestTaskActionHandler<OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload> {

    private final RequestTaskService requestTaskService;
    private final WorkflowService workflowService;

    @Override
    public void process(Long requestTaskId, RequestTaskActionType requestTaskActionType, AppUser appUser,
                        OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload payload) {
        RequestTask requestTask = requestTaskService.findTaskById(requestTaskId);
        OrganisationAccountUpdateDecisionPayload decision = payload.getDecision();

        OrganisationAccountUpdateRequestPayload requestPayload =
                (OrganisationAccountUpdateRequestPayload) requestTask.getRequest().getPayload();
        requestPayload.setDecision(decision);

        // on approve, the apply delegate runs within this call - a failure (e.g. CRN taken) rolls back and keeps the task open
        workflowService.completeTask(
                requestTask.getProcessTaskId(),
                Map.of(APPLICATION_APPROVED, decision.getDecision() == Decision.APPROVED));
    }

    @Override
    public List<RequestTaskActionType> getTypes() {
        return List.of(RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_REVIEW_SUBMIT_DECISION);
    }
}
