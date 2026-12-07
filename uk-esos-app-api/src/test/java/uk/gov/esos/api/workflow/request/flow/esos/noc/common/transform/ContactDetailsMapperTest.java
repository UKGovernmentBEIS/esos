package uk.gov.esos.api.workflow.request.flow.esos.noc.common.transform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import uk.gov.esos.api.common.domain.dto.CountyAddressDTO;
import uk.gov.esos.api.common.domain.dto.PhoneNumberDTO;
import uk.gov.esos.api.reporting.noc.phase3.domain.ContactPerson;
import uk.gov.esos.api.workflow.request.core.domain.dto.OrganisationParticipantDetails;

class ContactDetailsMapperTest {

	private final ContactDetailsMapper mapper = Mappers.getMapper(ContactDetailsMapper.class);
	
	@Test
    void toContactPerson() {
        OrganisationParticipantDetails participantDetails = OrganisationParticipantDetails.builder()
                .firstName("FirstName")
                .lastName("LastName")
                .jobTitle("Job")
                .email("fname@email.uk")
                .phoneNumber(PhoneNumberDTO.builder()
                        .countryCode("30")
                        .number("2101313131")
                        .build())
                .mobileNumber(PhoneNumberDTO.builder()
                        .countryCode("30")
                        .number("2102323231")
                        .build())
                .address(CountyAddressDTO.builder()
                        .line1("line1")
                        .line2("line2")
                        .city("city")
                        .county("county")
                        .postcode("postcode")
                        .build())
                .build();

        ContactPerson expected = ContactPerson.builder()
                .firstName("FirstName")
                .lastName("LastName")
                .jobTitle("Job")
                .email("fname@email.uk")
                .phoneNumber(PhoneNumberDTO.builder()
                        .countryCode("30")
                        .number("2101313131")
                        .build())
                .mobileNumber(PhoneNumberDTO.builder()
                        .countryCode("30")
                        .number("2102323231")
                        .build())
                .address(CountyAddressDTO.builder()
                        .line1("line1")
                        .line2("line2")
                        .city("city")
                        .county("county")
                        .postcode("postcode")
                        .build())
                .build();

        // Invoke
        ContactPerson actual = mapper.toContactPerson(participantDetails);

        // Verify
        assertThat(actual)
                .isInstanceOf(ContactPerson.class)
                .isEqualTo(expected);
    }
}
