package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateCancelService {

    private final RequestService requestService;

    public void addRequestAction(String requestId) {
        Request request = requestService.findRequestById(requestId);

        requestService.addActionToRequest(
                request,
                null,
                RequestActionType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_CANCELLED,
                request.getPayload().getOperatorAssignee()
        );
    }

}
