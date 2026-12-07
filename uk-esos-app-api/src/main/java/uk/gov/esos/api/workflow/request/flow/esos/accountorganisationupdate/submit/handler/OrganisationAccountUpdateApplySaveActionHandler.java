package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestTaskService;
import uk.gov.esos.api.workflow.request.flow.common.actionhandler.RequestTaskActionHandler;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service.OrganisationAccountUpdateApplyService;

import java.util.List;

@RequiredArgsConstructor
@Component
public class OrganisationAccountUpdateApplySaveActionHandler implements RequestTaskActionHandler<OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload> {

    private final RequestTaskService requestTaskService;
    private final OrganisationAccountUpdateApplyService organisationAccountUpdateApplyService;

    @Override
    public void process(Long requestTaskId, RequestTaskActionType requestTaskActionType, AppUser appUser,
                        OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload payload) {

        final RequestTask requestTask = requestTaskService.findTaskById(requestTaskId);
        organisationAccountUpdateApplyService.applySaveAction(payload, requestTask);
    }

    @Override
    public List<RequestTaskActionType> getTypes() {
        return List.of(RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_SAVE_APPLICATION);
    }
}
