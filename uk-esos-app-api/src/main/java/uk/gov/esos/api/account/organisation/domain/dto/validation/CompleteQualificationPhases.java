package uk.gov.esos.api.account.organisation.domain.dto.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = CompleteQualificationPhasesValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CompleteQualificationPhases {
    String message() default "Qualification status must contain exactly one entry per known phase";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
