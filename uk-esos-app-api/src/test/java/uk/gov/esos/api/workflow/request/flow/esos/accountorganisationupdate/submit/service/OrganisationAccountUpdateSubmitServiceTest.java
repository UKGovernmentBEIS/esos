package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountValidationService;
import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.ClassificationType;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.dto.CountyAddressDTO;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateOutcome;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateApplicationRequestTaskPayload;

import jakarta.validation.ConstraintViolationException;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateSubmitServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateSubmitService service;

    @Mock
    private OrganisationAccountUpdateValidationService validationService;

    @Mock
    private OrganisationAccountValidationService organisationAccountValidationService;

    @Test
    void submit_nonEssentialChanges_directApply() {
        final OrganisationAccountPayload original = buildDetails();
        final OrganisationAccountPayload updated = buildDetails();
        updated.setName("New org name");
        updated.setCompetentAuthority(CompetentAuthorityEnum.SCOTLAND);
        updated.setAddress(CountyAddressDTO.builder().line1("new line1").city("new city").build());
        updated.setCodes(ClassificationCodes.builder().type(ClassificationType.SIC).codes(List.of("9999")).build());
        final RequestTask requestTask = buildRequestTask(original, updated);

        OrganisationAccountUpdateOutcome outcome = service.submit(requestTask);

        assertThat(outcome).isEqualTo(OrganisationAccountUpdateOutcome.DIRECT_APPLY);
        verify(validationService, times(1)).validateUpdatedDetails(updated);
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isEqualTo(updated);
        assertThat(requestPayload(requestTask).getOriginalDetails()).isEqualTo(buildDetails());
        verify(organisationAccountValidationService, times(1)).validateSicCodes(updated.getCodes());
        verifyNoMoreInteractions(organisationAccountValidationService);
    }

    @Test
    void submit_invalidSicCodes_rejected() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setRegistrationNumber("87654321");
        updated.getCodes().setCodes(List.of("12345"));
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        doThrow(new BusinessException(ErrorCode.INVALID_SIC_CODES, "12345"))
                .when(organisationAccountValidationService).validateSicCodes(updated.getCodes());

        BusinessException ex = assertThrows(BusinessException.class, () -> service.submit(requestTask));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_SIC_CODES);
        // request payload untouched and the registration number is not checked
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isNull();
        verify(organisationAccountValidationService, times(1)).validateSicCodes(updated.getCodes());
        verifyNoMoreInteractions(organisationAccountValidationService);
    }

    @Test
    void submit_unchangedInvalidSicCode_otherFieldChanged_rejected() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setName("New org name");
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        doThrow(new BusinessException(ErrorCode.INVALID_SIC_CODES, "1234"))
                .when(organisationAccountValidationService).validateSicCodes(updated.getCodes());

        BusinessException ex = assertThrows(BusinessException.class, () -> service.submit(requestTask));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_SIC_CODES);
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isNull();
    }

    @Test
    void submit_wrongSicCodeCorrected_directApply() {
        final OrganisationAccountPayload original = buildDetails();
        final OrganisationAccountPayload updated = buildDetails();
        updated.getCodes().setCodes(List.of("01110"));
        final RequestTask requestTask = buildRequestTask(original, updated);

        OrganisationAccountUpdateOutcome outcome = service.submit(requestTask);

        assertThat(outcome).isEqualTo(OrganisationAccountUpdateOutcome.DIRECT_APPLY);
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isEqualTo(updated);
        // only the new codes are checked, the wrong original code does not block the correction
        verify(organisationAccountValidationService, times(1)).validateSicCodes(updated.getCodes());
        verifyNoMoreInteractions(organisationAccountValidationService);
    }

    @Test
    void submit_invalidPayload_rejected() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setName(null);
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        doThrow(new ConstraintViolationException(Set.of()))
                .when(validationService).validateUpdatedDetails(updated);

        assertThrows(ConstraintViolationException.class, () -> service.submit(requestTask));

        // request payload untouched
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isNull();
        verifyNoInteractions(organisationAccountValidationService);
    }

    @Test
    void submit_noChanges_rejected() {
        assertNoChangesRejected(buildDetails());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("singleFieldChanges")
    void submit_singleFieldChanged_accepted(String description, Consumer<OrganisationAccountPayload> modification) {
        final OrganisationAccountPayload updated = buildDetails();
        modification.accept(updated);
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        assertThat(service.submit(requestTask)).isNotNull();
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isEqualTo(updated);
    }

    static Stream<Arguments> singleFieldChanges() {
        return Stream.of(
                Arguments.of("registration number", (Consumer<OrganisationAccountPayload>) details ->
                        details.setRegistrationNumber("87654321")),
                Arguments.of("name", (Consumer<OrganisationAccountPayload>) details ->
                        details.setName("New org name")),
                Arguments.of("competent authority", (Consumer<OrganisationAccountPayload>) details ->
                        details.setCompetentAuthority(CompetentAuthorityEnum.SCOTLAND)),
                Arguments.of("address line1", (Consumer<OrganisationAccountPayload>) details ->
                        details.getAddress().setLine1("new line1")),
                Arguments.of("address line2", (Consumer<OrganisationAccountPayload>) details ->
                        details.getAddress().setLine2("new line2")),
                Arguments.of("address city", (Consumer<OrganisationAccountPayload>) details ->
                        details.getAddress().setCity("new city")),
                Arguments.of("address county", (Consumer<OrganisationAccountPayload>) details ->
                        details.getAddress().setCounty("new county")),
                Arguments.of("address postcode", (Consumer<OrganisationAccountPayload>) details ->
                        details.getAddress().setPostcode("new postcode")),
                Arguments.of("codes type", (Consumer<OrganisationAccountPayload>) details -> {
                    details.getCodes().setType(ClassificationType.OTHER);
                    details.getCodes().setOtherTypeName("other");
                }),
                Arguments.of("codes", (Consumer<OrganisationAccountPayload>) details ->
                        details.getCodes().setCodes(List.of("1234", "5678"))),
                Arguments.of("phase 3 qualification", (Consumer<OrganisationAccountPayload>) details ->
                        details.setQualificationStatuses(List.of(
                                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(false).reason("reason").build(),
                                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build()))),
                Arguments.of("phase 4 qualification", (Consumer<OrganisationAccountPayload>) details ->
                        details.setQualificationStatuses(List.of(
                                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
                                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(false).reason("reason").build())))
        );
    }

    @Test
    void submit_noChangesAndInvalidPayload_validationErrorFirst() {
        final OrganisationAccountPayload updated = buildDetails();
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        doThrow(new ConstraintViolationException(Set.of()))
                .when(validationService).validateUpdatedDetails(updated);

        assertThrows(ConstraintViolationException.class, () -> service.submit(requestTask));
    }

    @Test
    void submit_qualificationStatusesInDifferentOrder_directApply() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setName("New org name");
        updated.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build(),
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build()));
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        assertThat(service.submit(requestTask)).isEqualTo(OrganisationAccountUpdateOutcome.DIRECT_APPLY);
    }

    @Test
    void submit_registrationNumberChanged_reviewRequired() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setRegistrationNumber(" 87654321 ");

        assertEssentialChangeReviewRequired(updated);
        verify(organisationAccountValidationService, times(1))
                .validateActiveAccountRegistrationNumberExistence("87654321");
    }

    @Test
    void submit_registrationNumberChangedToExistingLiveAccount_rejected() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setRegistrationNumber("87654321");
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        doThrow(new BusinessException(ErrorCode.ACCOUNT_REGISTRATION_NUMBER_ALREADY_EXISTS, "87654321"))
                .when(organisationAccountValidationService).validateActiveAccountRegistrationNumberExistence("87654321");

        BusinessException exception = assertThrows(BusinessException.class, () -> service.submit(requestTask));

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_REGISTRATION_NUMBER_ALREADY_EXISTS);
        // request payload untouched
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isNull();
    }

    @Test
    void submit_registrationNumberRemoved_reviewRequired() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setRegistrationNumber(null);

        assertEssentialChangeReviewRequired(updated);
        verify(organisationAccountValidationService, never()).validateActiveAccountRegistrationNumberExistence(any());
    }

    @Test
    void submit_registrationNumberAdded_reviewRequired() {
        final OrganisationAccountPayload original = buildDetails();
        original.setRegistrationNumber(null);
        final RequestTask requestTask = buildRequestTask(original, buildDetails());

        assertReviewRequired(requestTask);
        verify(organisationAccountValidationService, times(1))
                .validateActiveAccountRegistrationNumberExistence("12345678");
    }

    @Test
    void submit_registrationNumberWhitespaceOnlyChanged_directApply() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setRegistrationNumber(" 12345678 ");
        updated.setName("New org name");
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        assertThat(service.submit(requestTask)).isEqualTo(OrganisationAccountUpdateOutcome.DIRECT_APPLY);
        verify(organisationAccountValidationService, never()).validateActiveAccountRegistrationNumberExistence(any());
    }

    @Test
    void submit_registrationNumberNullToBlank_directApply() {
        final OrganisationAccountPayload original = buildDetails();
        original.setRegistrationNumber(null);
        final OrganisationAccountPayload updated = buildDetails();
        updated.setRegistrationNumber("  ");
        updated.setName("New org name");
        final RequestTask requestTask = buildRequestTask(original, updated);

        assertThat(service.submit(requestTask)).isEqualTo(OrganisationAccountUpdateOutcome.DIRECT_APPLY);
        verify(organisationAccountValidationService, never()).validateActiveAccountRegistrationNumberExistence(any());
    }

    @Test
    void submit_phase3QualificationChanged_reviewRequired() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(false).reason("reason").build(),
                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build()));

        assertEssentialChangeReviewRequired(updated);
        verify(organisationAccountValidationService, never()).validateActiveAccountRegistrationNumberExistence(any());
    }

    @Test
    void submit_phase4QualificationChanged_reviewRequired() {
        final OrganisationAccountPayload updated = buildDetails();
        updated.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(false).reason("reason").build()));

        assertEssentialChangeReviewRequired(updated);
        verify(organisationAccountValidationService, never()).validateActiveAccountRegistrationNumberExistence(any());
    }

    @Test
    void submit_qualificationStatusMissingToNotQualified_directApply() {
        final OrganisationAccountPayload original = buildDetails();
        original.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build()));
        final OrganisationAccountPayload updated = buildDetails();
        updated.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(false).reason("reason").build()));
        final RequestTask requestTask = buildRequestTask(original, updated);

        assertThat(service.submit(requestTask)).isEqualTo(OrganisationAccountUpdateOutcome.DIRECT_APPLY);
    }

    @Test
    void submit_qualificationStatusMissingToQualified_reviewRequired() {
        final OrganisationAccountPayload original = buildDetails();
        original.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build()));
        final RequestTask requestTask = buildRequestTask(original, buildDetails());

        assertReviewRequired(requestTask);
        verify(organisationAccountValidationService, never()).validateActiveAccountRegistrationNumberExistence(any());
    }

    @Test
    void submit_qualificationReasonOnlyChanged_directApply() {
        final OrganisationAccountPayload original = buildDetails();
        original.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(false).reason("old reason").build(),
                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build()));
        final OrganisationAccountPayload updated = buildDetails();
        updated.setQualificationStatuses(List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(false).reason("new reason").build(),
                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build()));
        final RequestTask requestTask = buildRequestTask(original, updated);

        assertThat(service.submit(requestTask)).isEqualTo(OrganisationAccountUpdateOutcome.DIRECT_APPLY);
    }

    private void assertNoChangesRejected(OrganisationAccountPayload updated) {
        final RequestTask requestTask = buildRequestTask(buildDetails(), updated);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.submit(requestTask));

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ORGANISATION_ACCOUNT_UPDATE_NO_CHANGES);
        // request payload untouched
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isNull();
        verifyNoInteractions(organisationAccountValidationService);
    }

    private void assertEssentialChangeReviewRequired(OrganisationAccountPayload updated) {
        assertReviewRequired(buildRequestTask(buildDetails(), updated));
    }

    private void assertReviewRequired(RequestTask requestTask) {
        final OrganisationAccountPayload updated =
                ((OrganisationAccountUpdateApplicationRequestTaskPayload) requestTask.getPayload()).getUpdatedDetails();

        assertThat(service.submit(requestTask)).isEqualTo(OrganisationAccountUpdateOutcome.REVIEW_REQUIRED);
        // copied so the review task initializer and the apply step can use it
        assertThat(requestPayload(requestTask).getUpdatedDetails()).isEqualTo(updated);
        assertThat(requestPayload(requestTask).getOriginalDetails()).isNotEqualTo(updated);
    }

    private OrganisationAccountUpdateRequestPayload requestPayload(RequestTask requestTask) {
        return (OrganisationAccountUpdateRequestPayload) requestTask.getRequest().getPayload();
    }

    private RequestTask buildRequestTask(OrganisationAccountPayload original, OrganisationAccountPayload updated) {
        return RequestTask.builder()
                .request(Request.builder()
                        .id("ACU00015-1")
                        .payload(OrganisationAccountUpdateRequestPayload.builder()
                                .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                                .originalDetails(original)
                                .build())
                        .build())
                .payload(OrganisationAccountUpdateApplicationRequestTaskPayload.builder()
                        .payloadType(RequestTaskPayloadType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_PAYLOAD)
                        .updatedDetails(updated)
                        .build())
                .build();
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
