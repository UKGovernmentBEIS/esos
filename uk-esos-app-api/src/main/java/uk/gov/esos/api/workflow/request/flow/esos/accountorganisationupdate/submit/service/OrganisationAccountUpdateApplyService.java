package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateApplicationRequestTaskPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload;

@Service
public class OrganisationAccountUpdateApplyService {

    @Transactional
    public void applySaveAction(OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload taskActionPayload, RequestTask requestTask) {
        OrganisationAccountUpdateApplicationRequestTaskPayload taskPayload =
                (OrganisationAccountUpdateApplicationRequestTaskPayload) requestTask.getPayload();

        taskPayload.setUpdatedDetails(taskActionPayload.getUpdatedDetails());
    }
}
