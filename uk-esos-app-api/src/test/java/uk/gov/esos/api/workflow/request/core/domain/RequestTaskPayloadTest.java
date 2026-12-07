package uk.gov.esos.api.workflow.request.core.domain;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import org.junit.jupiter.api.Test;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.ClassificationType;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.dto.CountyAddressDTO;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain.OrganisationAccountUpdateReviewRequestTaskPayload;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class RequestTaskPayloadTest {

    @Test
    void everyPayloadType_isRegisteredAsJsonSubType() {
        Set<String> jsonSubTypeNames = Arrays.stream(RequestTaskPayload.class.getAnnotation(JsonSubTypes.class).value())
                .map(JsonSubTypes.Type::name)
                .collect(Collectors.toSet());

        assertThat(jsonSubTypeNames).containsExactlyInAnyOrderElementsOf(payloadTypeNames());
    }

    @Test
    void everyPayloadType_isRegisteredAsDiscriminatorMapping() {
        Set<String> discriminatorValues = Arrays.stream(RequestTaskPayload.class.getAnnotation(Schema.class).discriminatorMapping())
                .map(DiscriminatorMapping::value)
                .collect(Collectors.toSet());

        assertThat(discriminatorValues).containsExactlyInAnyOrderElementsOf(payloadTypeNames());
    }

    @Test
    void organisationAccountUpdateReviewPayload_jsonRoundTrip() throws Exception {
        final ObjectMapper objectMapper = new ObjectMapper();
        final OrganisationAccountUpdateReviewRequestTaskPayload payload =
                OrganisationAccountUpdateReviewRequestTaskPayload.builder()
                        .payloadType(RequestTaskPayloadType.ORGANISATION_ACCOUNT_UPDATE_REVIEW_PAYLOAD)
                        .originalDetails(buildAccountPayload("12345678", true, null))
                        .updatedDetails(buildAccountPayload("87654321", false, "No longer qualifies"))
                        .build();

        RequestTaskPayload actual = objectMapper.readValue(objectMapper.writeValueAsString(payload), RequestTaskPayload.class);

        assertThat(actual)
                .isInstanceOf(OrganisationAccountUpdateReviewRequestTaskPayload.class)
                .isEqualTo(payload);
    }

    private static OrganisationAccountPayload buildAccountPayload(String registrationNumber, boolean qualifiedP3, String reasonP3) {
        return OrganisationAccountPayload.builder()
                .registrationNumber(registrationNumber)
                .name("Org")
                .competentAuthority(CompetentAuthorityEnum.ENGLAND)
                .address(CountyAddressDTO.builder().line1("line1").city("city").county("county").postcode("postcode").build())
                .codes(ClassificationCodes.builder().type(ClassificationType.SIC).codes(List.of("12345")).build())
                .qualificationStatuses(List.of(
                        QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(qualifiedP3).reason(reasonP3).build(),
                        QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build()))
                .build();
    }

    private static Set<String> payloadTypeNames() {
        return Arrays.stream(RequestTaskPayloadType.values())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }
}
