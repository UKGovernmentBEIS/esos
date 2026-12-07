package uk.gov.esos.api.account.organisation.domain.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import uk.gov.esos.api.common.domain.Phase;

import static org.assertj.core.api.Assertions.assertThat;

class QualificationStatusDTOTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void validate_when_qualified_true_and_reason_absent_valid() {
        QualificationStatusDTO qualificationStatus = QualificationStatusDTO.builder()
                .phase(Phase.PHASE_3)
                .qualified(true)
                .build();

        final Set<ConstraintViolation<QualificationStatusDTO>> violations = validator.validate(qualificationStatus);

        assertThat(violations).isEmpty();
    }

    @Test
    void validate_when_qualified_false_and_reason_present_valid() {
        QualificationStatusDTO qualificationStatus = QualificationStatusDTO.builder()
                .phase(Phase.PHASE_3)
                .qualified(false)
                .reason("did not qualify")
                .build();

        final Set<ConstraintViolation<QualificationStatusDTO>> violations = validator.validate(qualificationStatus);

        assertThat(violations).isEmpty();
    }

    @Test
    void validate_when_qualified_false_and_reason_missing_invalid() {
        QualificationStatusDTO qualificationStatus = QualificationStatusDTO.builder()
                .phase(Phase.PHASE_3)
                .qualified(false)
                .build();

        final Set<ConstraintViolation<QualificationStatusDTO>> violations = validator.validate(qualificationStatus);

        assertThat(violations).isNotEmpty();
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .containsExactly("{account.organisation.qualificationStatus.reason}");
    }

    @Test
    void validate_when_qualified_true_and_reason_present_invalid() {
        QualificationStatusDTO qualificationStatus = QualificationStatusDTO.builder()
                .phase(Phase.PHASE_3)
                .qualified(true)
                .reason("should not be here")
                .build();

        final Set<ConstraintViolation<QualificationStatusDTO>> violations = validator.validate(qualificationStatus);

        assertThat(violations).isNotEmpty();
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .containsExactly("{account.organisation.qualificationStatus.reason}");
    }

    @Test
    void validate_when_qualified_false_and_reason_blank_invalid() {
        QualificationStatusDTO qualificationStatus = QualificationStatusDTO.builder()
                .phase(Phase.PHASE_4)
                .qualified(false)
                .reason("   ")
                .build();

        final Set<ConstraintViolation<QualificationStatusDTO>> violations = validator.validate(qualificationStatus);

        assertThat(violations).isNotEmpty();
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .containsExactly("{account.organisation.qualificationStatus.reason}");
    }

    @Test
    void validate_when_qualified_null_invalid() {
        QualificationStatusDTO qualificationStatus = QualificationStatusDTO.builder()
                .phase(Phase.PHASE_3)
                .build();

        final Set<ConstraintViolation<QualificationStatusDTO>> violations = validator.validate(qualificationStatus);

        assertThat(violations).isNotEmpty();
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("{account.organisation.qualificationStatus.qualified.notEmpty}");
    }

    @Test
    void validate_when_phase_null_invalid() {
        QualificationStatusDTO qualificationStatus = QualificationStatusDTO.builder()
                .qualified(true)
                .build();

        final Set<ConstraintViolation<QualificationStatusDTO>> violations = validator.validate(qualificationStatus);

        assertThat(violations).isNotEmpty();
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("{account.organisation.qualificationStatus.phase.notEmpty}");
    }
}
