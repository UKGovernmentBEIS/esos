package uk.gov.esos.api.account.organisation.domain.dto.validation;

import org.junit.jupiter.api.Test;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CompleteQualificationPhasesValidatorTest {

    private final CompleteQualificationPhasesValidator validator = new CompleteQualificationPhasesValidator();

    @Test
    void isValid_completeList_valid() {
        List<QualificationStatusDTO> statuses = List.of(
            QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
            QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build()
        );

        assertThat(validator.isValid(statuses, null)).isTrue();
    }

    @Test
    void isValid_missingPhase_invalid() {
        List<QualificationStatusDTO> statuses = List.of(
            QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build()
        );

        assertThat(validator.isValid(statuses, null)).isFalse();
    }

    @Test
    void isValid_duplicatePhase_invalid() {
        List<QualificationStatusDTO> statuses = List.of(
            QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
            QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(false).reason("duplicate").build()
        );

        assertThat(validator.isValid(statuses, null)).isFalse();
    }

    @Test
    void isValid_emptyList_invalid() {
        assertThat(validator.isValid(List.of(), null)).isFalse();
    }

    @Test
    void isValid_nullList_valid() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @Test
    void isValid_listContainingNullElement_invalid() {
        List<QualificationStatusDTO> statuses = new ArrayList<>();
        statuses.add(QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build());
        statuses.add(null);

        assertThat(validator.isValid(statuses, null)).isFalse();
    }

    @Test
    void isValid_elementWithNullPhase_invalid() {
        List<QualificationStatusDTO> statuses = List.of(
            QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
            QualificationStatusDTO.builder().qualified(true).build()
        );

        assertThat(validator.isValid(statuses, null)).isFalse();
    }
}
