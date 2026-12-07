package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateValidationService {

    private final Validator validator;

    public void validateUpdatedDetails(OrganisationAccountPayload updatedDetails) {
        if (updatedDetails == null) {
            throw new BusinessException(ErrorCode.FORM_VALIDATION);
        }

        Set<ConstraintViolation<OrganisationAccountPayload>> violations = validator.validate(updatedDetails);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
