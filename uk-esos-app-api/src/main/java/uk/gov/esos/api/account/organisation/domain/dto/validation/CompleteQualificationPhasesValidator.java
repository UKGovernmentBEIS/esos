package uk.gov.esos.api.account.organisation.domain.dto.validation;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;

/**
 * Validates against {@link Phase#values()} rather than named phases, so a future
 * phase (e.g. PHASE_5) is automatically required here without changing this validator.
 */
public class CompleteQualificationPhasesValidator
        implements ConstraintValidator<CompleteQualificationPhases, List<QualificationStatusDTO>> {

    @Override
    public boolean isValid(List<QualificationStatusDTO> value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        if (value.stream().anyMatch(status -> status == null || status.getPhase() == null)) {
            return false;
        }

        Set<Phase> phases = new HashSet<>();
        for (QualificationStatusDTO status : value) {
            if (!phases.add(status.getPhase())) {
                return false;
            }
        }

        return phases.equals(EnumSet.allOf(Phase.class));
    }
}
