package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.ClassificationType;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.dto.CountyAddressDTO;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrganisationAccountUpdateValidationServiceTest {

    private OrganisationAccountUpdateValidationService service;

    @BeforeEach
    void setUp() {
        service = new OrganisationAccountUpdateValidationService(Validation.buildDefaultValidatorFactory().getValidator());
    }

    @Test
    void validateUpdatedDetails_valid() {
        assertDoesNotThrow(() -> service.validateUpdatedDetails(buildDetails()));
    }

    @Test
    void validateUpdatedDetails_blankName_invalid() {
        final OrganisationAccountPayload updatedDetails = buildDetails();
        updatedDetails.setName(" ");

        assertViolations(updatedDetails, "name");
    }

    @Test
    void validateUpdatedDetails_missingLocation_invalid() {
        final OrganisationAccountPayload updatedDetails = buildDetails();
        updatedDetails.setCompetentAuthority(null);

        assertViolations(updatedDetails, "competentAuthority");
    }

    @Test
    void validateUpdatedDetails_incompleteQualificationPhases_invalid() {
        final OrganisationAccountPayload updatedDetails = buildDetails();
        updatedDetails.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build()));

        assertViolations(updatedDetails, "qualificationStatuses");
    }

    @Test
    void validateUpdatedDetails_null() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.validateUpdatedDetails(null));

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.FORM_VALIDATION);
    }

    private void assertViolations(OrganisationAccountPayload updatedDetails, String... propertyPaths) {
        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
                () -> service.validateUpdatedDetails(updatedDetails));

        assertThat(exception.getConstraintViolations())
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly(propertyPaths);
    }

    private OrganisationAccountPayload buildDetails() {
        return OrganisationAccountPayload.builder()
                .registrationNumber("12345678")
                .name("Org name")
                .competentAuthority(CompetentAuthorityEnum.WALES)
                .address(CountyAddressDTO.builder().line1("line1").city("city").county("county").postcode("postcode").build())
                .codes(ClassificationCodes.builder().type(ClassificationType.SIC).codes(List.of("1234")).build())
                .qualificationStatuses(List.of(
                        QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
                        QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build()))
                .build();
    }
}
