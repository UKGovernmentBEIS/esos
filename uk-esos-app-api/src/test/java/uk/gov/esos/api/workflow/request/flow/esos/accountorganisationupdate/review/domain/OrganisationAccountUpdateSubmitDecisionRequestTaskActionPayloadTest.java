package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionPayloadType;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayloadTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void valid() {
        assertThat(validator.validate(buildPayload(Decision.REJECTED, "reason"))).isEmpty();
    }

    @Test
    void invalid_noDecision() {
        assertThat(violationMessages(buildPayload(null, "reason")))
                .containsExactly("{organisationAccountUpdateDecision.decision.notEmpty}");
    }

    @Test
    void invalid_blankReason() {
        assertThat(violationMessages(buildPayload(Decision.APPROVED, " ")))
                .containsExactly("{organisationAccountUpdateDecision.reason.notEmpty}");
    }

    @Test
    void invalid_reasonTooLong() {
        assertThat(violationMessages(buildPayload(Decision.APPROVED, "a".repeat(10001))))
                .containsExactly("{organisationAccountUpdateDecision.reason.typeMismatch}");
    }

    @Test
    void invalid_noDecisionPayload() {
        OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload payload =
                OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload.builder()
                        .payloadType(RequestTaskActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_DECISION_PAYLOAD)
                        .build();

        assertThat(validator.validate(payload)).isNotEmpty();
    }

    private Set<String> violationMessages(OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload payload) {
        Set<ConstraintViolation<OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload>> violations = validator.validate(payload);
        return violations.stream().map(ConstraintViolation::getMessageTemplate).collect(Collectors.toSet());
    }

    private OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload buildPayload(Decision decision, String reason) {
        return OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload.builder()
                .payloadType(RequestTaskActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_DECISION_PAYLOAD)
                .decision(OrganisationAccountUpdateDecisionPayload.builder().decision(decision).reason(reason).build())
                .build();
    }
}
