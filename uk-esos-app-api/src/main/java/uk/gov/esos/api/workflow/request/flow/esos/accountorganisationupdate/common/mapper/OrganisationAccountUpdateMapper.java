package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountDTO;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.common.transform.MapperConfig;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionPayloadType;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateApplicationSubmittedRequestActionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

@Mapper(componentModel = "spring", config = MapperConfig.class)
public interface OrganisationAccountUpdateMapper {

    OrganisationAccountPayload toOrganisationAccountPayload(OrganisationAccountDTO organisationAccountDTO);

    @Mapping(target = "payloadType", source = "payloadType")
    OrganisationAccountUpdateApplicationSubmittedRequestActionPayload toOrganisationAccountUpdateApplicationSubmittedRequestActionPayload(
            OrganisationAccountUpdateRequestPayload requestPayload, RequestActionPayloadType payloadType);
}
