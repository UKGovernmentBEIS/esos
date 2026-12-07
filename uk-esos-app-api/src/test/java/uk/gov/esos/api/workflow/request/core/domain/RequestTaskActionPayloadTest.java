package uk.gov.esos.api.workflow.request.core.domain;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionPayloadType;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain.OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class RequestTaskActionPayloadTest {

    @Test
    void everyPayloadType_isRegisteredAsJsonSubType() {
        Set<String> jsonSubTypeNames = Arrays.stream(RequestTaskActionPayload.class.getAnnotation(JsonSubTypes.class).value())
                .map(JsonSubTypes.Type::name)
                .collect(Collectors.toSet());
        Set<String> payloadTypeNames = Arrays.stream(RequestTaskActionPayloadType.values())
                .map(Enum::name)
                .collect(Collectors.toSet());

        assertThat(jsonSubTypeNames).containsExactlyInAnyOrderElementsOf(payloadTypeNames);
    }

    @Test
    void organisationAccountUpdateSubmitDecisionPayload_deserialisedFromUnwrappedJson() throws Exception {
        final String json = """
                {"payloadType": "ORGANISATION_ACCOUNT_UPDATE_SUBMIT_DECISION_PAYLOAD", "decision": "APPROVED", "reason": "reason"}
                """;

        RequestTaskActionPayload actual = new ObjectMapper().readValue(json, RequestTaskActionPayload.class);

        assertThat(actual).isEqualTo(OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload.builder()
                .payloadType(RequestTaskActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_DECISION_PAYLOAD)
                .decision(OrganisationAccountUpdateDecisionPayload.builder().decision(Decision.APPROVED).reason("reason").build())
                .build());
    }
}
