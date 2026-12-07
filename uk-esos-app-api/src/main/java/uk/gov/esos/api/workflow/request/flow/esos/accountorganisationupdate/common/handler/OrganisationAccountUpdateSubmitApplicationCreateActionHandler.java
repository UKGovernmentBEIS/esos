package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.handler;

import lombok.RequiredArgsConstructor;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Component;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountDTO;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.actionhandler.RequestAccountCreateActionHandler;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestCreateActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.mapper.OrganisationAccountUpdateMapper;

@Component
@RequiredArgsConstructor
public class OrganisationAccountUpdateSubmitApplicationCreateActionHandler
        implements RequestAccountCreateActionHandler<RequestCreateActionEmptyPayload> {

    private final StartProcessRequestService startProcessRequestService;
    private final OrganisationAccountQueryService organisationAccountQueryService;
    private static final OrganisationAccountUpdateMapper ORGANISATION_ACCOUNT_UPDATE_MAPPER = Mappers.getMapper(OrganisationAccountUpdateMapper.class);

    @Override
    public String process(Long accountId, RequestCreateActionType type, RequestCreateActionEmptyPayload payload, AppUser appUser) {
        // getOrganisationAccountById- so codes and qualification statuses are populated
        OrganisationAccountDTO account = organisationAccountQueryService.getOrganisationAccountById(accountId);

        RequestParams requestParams = RequestParams.builder()
                .type(RequestType.ORGANISATION_ACCOUNT_UPDATE)
                .accountId(accountId)
                .requestPayload(OrganisationAccountUpdateRequestPayload.builder()
                        .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                        .operatorAssignee(appUser.getUserId())
                        .originalDetails(ORGANISATION_ACCOUNT_UPDATE_MAPPER.toOrganisationAccountPayload(account))
                        .updatedDetails(ORGANISATION_ACCOUNT_UPDATE_MAPPER.toOrganisationAccountPayload(account))
                        .build())
                .build();

        Request request = startProcessRequestService.startProcess(requestParams);
        return request.getId();
    }

    @Override
    public RequestCreateActionType getType() {
        return RequestCreateActionType.ORGANISATION_ACCOUNT_UPDATE;
    }
}
