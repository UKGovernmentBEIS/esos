package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountUpdateService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateApplyAccountDetailsService {

    private final RequestService requestService;
    private final OrganisationAccountUpdateService organisationAccountUpdateService;

    public void applyAccountDetails(String requestId) {
        Request request = requestService.findRequestById(requestId);
        OrganisationAccountUpdateRequestPayload requestPayload = (OrganisationAccountUpdateRequestPayload) request.getPayload();

        organisationAccountUpdateService.updateOrganisationAccountDetails(request.getAccountId(), requestPayload.getUpdatedDetails());
    }
}
