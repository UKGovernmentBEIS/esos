package uk.gov.esos.api.workflow.request.core.domain;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import org.junit.jupiter.api.Test;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionPayloadType;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class RequestActionPayloadTest {

    @Test
    void everyPayloadType_isRegisteredAsJsonSubType() {
        Set<String> jsonSubTypeNames = Arrays.stream(RequestActionPayload.class.getAnnotation(JsonSubTypes.class).value())
                .map(JsonSubTypes.Type::name)
                .collect(Collectors.toSet());

        assertThat(jsonSubTypeNames).containsExactlyInAnyOrderElementsOf(payloadTypeNames());
    }

    @Test
    void everyPayloadType_isRegisteredAsDiscriminatorMapping() {
        Set<String> discriminatorValues = Arrays.stream(RequestActionPayload.class.getAnnotation(Schema.class).discriminatorMapping())
                .map(DiscriminatorMapping::value)
                .collect(Collectors.toSet());

        assertThat(discriminatorValues).containsExactlyInAnyOrderElementsOf(payloadTypeNames());
    }

    private static Set<String> payloadTypeNames() {
        return Arrays.stream(RequestActionPayloadType.values())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }
}
