package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain.OrganisationAccountUpdateDecisionSubmittedRequestActionPayload;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateDecisionSubmittedAddRequestActionService {

    private final RequestService requestService;

    public void addRequestAction(String requestId) {
        Request request = requestService.findRequestById(requestId);
        OrganisationAccountUpdateRequestPayload requestPayload = (OrganisationAccountUpdateRequestPayload) request.getPayload();
        OrganisationAccountUpdateDecisionPayload decision = requestPayload.getDecision();

        OrganisationAccountUpdateDecisionSubmittedRequestActionPayload requestActionPayload =
                OrganisationAccountUpdateDecisionSubmittedRequestActionPayload.builder()
                        .payloadType(RequestActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_DECISION_SUBMITTED_PAYLOAD)
                        .decision(decision)
                        .updatedDetails(requestPayload.getUpdatedDetails())
                        .build();

        requestService.addActionToRequest(
                request,
                requestActionPayload,
                decision.getDecision() == Decision.APPROVED
                        ? RequestActionType.ORGANISATION_ACCOUNT_UPDATE_APPROVED
                        : RequestActionType.ORGANISATION_ACCOUNT_UPDATE_REJECTED,
                requestPayload.getRegulatorAssignee());
    }
}
