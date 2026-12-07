package uk.gov.esos.api.workflow.request.flow.esos.noc.common.transform;

import org.mapstruct.Mapper;

import uk.gov.esos.api.common.transform.MapperConfig;
import uk.gov.esos.api.reporting.noc.phase3.domain.ContactPerson;
import uk.gov.esos.api.workflow.request.core.domain.dto.OrganisationParticipantDetails;

@Mapper(componentModel = "spring", config = MapperConfig.class)
public interface ContactDetailsMapper {

	ContactPerson toContactPerson(OrganisationParticipantDetails organisationParticipantDetails);
}
