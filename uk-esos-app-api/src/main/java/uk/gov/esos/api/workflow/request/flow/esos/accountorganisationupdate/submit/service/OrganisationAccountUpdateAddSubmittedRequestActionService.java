package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import lombok.RequiredArgsConstructor;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateApplicationSubmittedRequestActionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.mapper.OrganisationAccountUpdateMapper;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateAddSubmittedRequestActionService {

    private final RequestService requestService;
    private static final OrganisationAccountUpdateMapper ORGANISATION_ACCOUNT_UPDATE_MAPPER = Mappers.getMapper(OrganisationAccountUpdateMapper.class);

    public void addRequestAction(Request request, String submitterId) {
        OrganisationAccountUpdateRequestPayload requestPayload = (OrganisationAccountUpdateRequestPayload) request.getPayload();

        OrganisationAccountUpdateApplicationSubmittedRequestActionPayload requestActionPayload =
                ORGANISATION_ACCOUNT_UPDATE_MAPPER
                        .toOrganisationAccountUpdateApplicationSubmittedRequestActionPayload(
                                requestPayload,
                                RequestActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_SUBMITTED_PAYLOAD
                        );

        requestService.addActionToRequest(
                request,
                requestActionPayload,
                RequestActionType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_SUBMITTED,
                submitterId
        );
    }
}
