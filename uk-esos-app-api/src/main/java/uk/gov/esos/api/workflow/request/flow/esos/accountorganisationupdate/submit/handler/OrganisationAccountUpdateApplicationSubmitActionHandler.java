package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestTaskService;
import uk.gov.esos.api.workflow.request.flow.common.actionhandler.RequestTaskActionHandler;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestTaskActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateOutcome;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service.OrganisationAccountUpdateAddSubmittedRequestActionService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service.OrganisationAccountUpdateSubmitService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OrganisationAccountUpdateApplicationSubmitActionHandler implements RequestTaskActionHandler<RequestTaskActionEmptyPayload> {

    private final RequestTaskService requestTaskService;
    private final OrganisationAccountUpdateSubmitService submitService;
    private final OrganisationAccountUpdateAddSubmittedRequestActionService addSubmittedRequestActionService;
    private final WorkflowService workflowService;

    @Override
    public void process(Long requestTaskId, RequestTaskActionType requestTaskActionType, AppUser appUser, RequestTaskActionEmptyPayload payload) {
        RequestTask requestTask = requestTaskService.findTaskById(requestTaskId);

        OrganisationAccountUpdateOutcome outcome = submitService.submit(requestTask);

        requestTask.getRequest().setSubmissionDate(LocalDateTime.now());

        // timeline event for both outcomes (direct apply and review), added before the process moves on
        addSubmittedRequestActionService.addRequestAction(requestTask.getRequest(), appUser.getUserId());

        workflowService.completeTask(requestTask.getProcessTaskId(),
                Map.of(BpmnProcessConstants.REQUEST_ID, requestTask.getRequest().getId(),
                        BpmnProcessConstants.ORGANISATION_ACCOUNT_UPDATE_OUTCOME, outcome.name()));
    }

    @Override
    public List<RequestTaskActionType> getTypes() {
        return List.of(RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_APPLICATION);
    }
}
