package uk.gov.esos.api.account.organisation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.account.organisation.domain.ClassificationCode;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.ClassificationType;
import uk.gov.esos.api.common.domain.CountyAddress;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.dto.CountyAddressDTO;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateServiceTest {

	@InjectMocks
    private OrganisationAccountUpdateService organisationAccountUpdateService;

    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;

    @Mock
    private OrganisationAccountValidationService organisationAccountValidationService;


    @Test
    void updateOrganisationAccountDetails_appliesAllFields() {
        Long accountId = 1L;
        OrganisationAccount account = createAccount(accountId, "accountName");
        account.setCompetentAuthority(CompetentAuthorityEnum.ENGLAND);
        account.setLocation(CompetentAuthorityEnum.ENGLAND);
        List<ClassificationCode> codes = new ArrayList<>();
        codes.add(ClassificationCode.builder().account(account).type(ClassificationType.SIC).code("code").build());
        account.setClassificationCodes(codes);
        QualificationStatus phase3 = QualificationStatus.builder().id(10L).account(account).phase(Phase.PHASE_3).qualified(false).reason("old reason").build();
        QualificationStatus phase4 = QualificationStatus.builder().id(11L).account(account).phase(Phase.PHASE_4).qualified(true).build();
        List<QualificationStatus> qualificationStatuses = new ArrayList<>(List.of(phase3, phase4));
        account.setQualificationStatuses(qualificationStatuses);

        ClassificationCodes newCodes = ClassificationCodes.builder().type(ClassificationType.SIC).codes(List.of("newCode1", "newCode2")).build();
        OrganisationAccountPayload accountDetails = OrganisationAccountPayload.builder()
                .registrationNumber(" CD654321 ")
                .name("newAccountName")
                .competentAuthority(CompetentAuthorityEnum.WALES)
                .address(buildAddressDTO())
                .codes(newCodes)
                .qualificationStatuses(List.of(
                        QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
                        QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(false).reason("new reason").build()))
                .build();

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);

        organisationAccountUpdateService.updateOrganisationAccountDetails(accountId, accountDetails);

        assertThat(account.getName()).isEqualTo("newAccountName");
        assertThat(account.getLocation()).isEqualTo(CompetentAuthorityEnum.WALES);
        assertThat(account.getCompetentAuthority()).isEqualTo(CompetentAuthorityEnum.ENGLAND);
        assertThat(account.getAddress()).isEqualTo(CountyAddress.builder()
                .county("newCounty").line1("newLine1").postcode("newPostcode").city("newCity").build());
        assertThat(account.getClassificationCodes()).isSameAs(codes)
                .extracting(ClassificationCode::getCode).containsExactly("newCode1", "newCode2");
        verify(organisationAccountValidationService, times(1)).validateSicCodes(newCodes);
        assertThat(account.getRegistrationNumber()).isEqualTo("CD654321");
        verify(organisationAccountValidationService, times(1)).validateActiveAccountRegistrationNumberExistenceForUpdate("CD654321");
        // updated in place - same rows, no new ones
        assertThat(account.getQualificationStatuses()).isSameAs(qualificationStatuses).containsExactly(phase3, phase4);
        assertThat(phase3.getId()).isEqualTo(10L);
        assertThat(phase3.getQualified()).isTrue();
        assertThat(phase3.getReason()).isNull();
        assertThat(phase4.getId()).isEqualTo(11L);
        assertThat(phase4.getQualified()).isFalse();
        assertThat(phase4.getReason()).isEqualTo("new reason");
        verify(organisationAccountQueryService, times(1)).getAccountById(accountId);
    }

    @Test
    void updateOrganisationAccountDetails_registrationNumberUnchanged_notValidated() {
        Long accountId = 1L;
        OrganisationAccount account = createAccountWithDetails(accountId);

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);

        organisationAccountUpdateService.updateOrganisationAccountDetails(accountId, buildAccountDetails(" AB123456 "));

        assertThat(account.getRegistrationNumber()).isEqualTo("AB123456");
        verify(organisationAccountValidationService, never()).validateActiveAccountRegistrationNumberExistenceForUpdate(any());
    }

    @Test
    void updateOrganisationAccountDetails_invalidSicCodes_throws() {
        Long accountId = 1L;
        OrganisationAccount account = createAccountWithDetails(accountId);
        List<ClassificationCode> existingCodes = account.getClassificationCodes();
        existingCodes.add(ClassificationCode.builder().account(account).type(ClassificationType.SIC).code("01110").build());
        OrganisationAccountPayload accountDetails = buildAccountDetails("AB123456");

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        doThrow(new BusinessException(ErrorCode.INVALID_SIC_CODES, "code"))
                .when(organisationAccountValidationService).validateSicCodes(accountDetails.getCodes());

        BusinessException exception = assertThrows(BusinessException.class, () ->
                organisationAccountUpdateService.updateOrganisationAccountDetails(accountId, accountDetails));

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.INVALID_SIC_CODES);
        assertThat(account.getClassificationCodes()).extracting(ClassificationCode::getCode).containsExactly("01110");
    }

    @Test
    void updateOrganisationAccountDetails_registrationNumberRemoved() {
        Long accountId = 1L;
        OrganisationAccount account = createAccountWithDetails(accountId);

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);

        organisationAccountUpdateService.updateOrganisationAccountDetails(accountId, buildAccountDetails("  "));

        assertThat(account.getRegistrationNumber()).isNull();
        // the validation skips null
        verify(organisationAccountValidationService, times(1)).validateActiveAccountRegistrationNumberExistenceForUpdate(null);
    }

    @Test
    void updateOrganisationAccountDetails_companyNotFound_throws() {
        Long accountId = 1L;
        OrganisationAccount account = createAccountWithDetails(accountId);

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        doThrow(new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "CD654321"))
                .when(organisationAccountValidationService).validateActiveAccountRegistrationNumberExistenceForUpdate("CD654321");

        BusinessException exception = assertThrows(BusinessException.class, () ->
                organisationAccountUpdateService.updateOrganisationAccountDetails(accountId, buildAccountDetails("CD654321")));

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);
        assertThat(account.getRegistrationNumber()).isEqualTo("AB123456");
    }

    @Test
    void updateOrganisationAccountDetails_registrationNumberTaken_throws() {
        Long accountId = 1L;
        OrganisationAccount account = createAccountWithDetails(accountId);

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);
        doThrow(new BusinessException(ErrorCode.ACCOUNT_REGISTRATION_NUMBER_ALREADY_EXISTS, "CD654321"))
                .when(organisationAccountValidationService).validateActiveAccountRegistrationNumberExistenceForUpdate("CD654321");

        BusinessException exception = assertThrows(BusinessException.class, () ->
                organisationAccountUpdateService.updateOrganisationAccountDetails(accountId, buildAccountDetails("CD654321")));

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_REGISTRATION_NUMBER_ALREADY_EXISTS);
        assertThat(account.getRegistrationNumber()).isEqualTo("AB123456");
    }

    @Test
    void updateOrganisationAccountDetails_qualificationStatusMissingForPhase_added() {
        Long accountId = 1L;
        OrganisationAccount account = createAccountWithDetails(accountId);
        QualificationStatus phase3 = QualificationStatus.builder().id(10L).account(account).phase(Phase.PHASE_3).qualified(true).build();
        account.setQualificationStatuses(new ArrayList<>(List.of(phase3)));

        when(organisationAccountQueryService.getAccountById(accountId)).thenReturn(account);

        organisationAccountUpdateService.updateOrganisationAccountDetails(accountId, buildAccountDetails("AB123456"));

        assertThat(account.getQualificationStatuses()).hasSize(2);
        assertThat(account.getQualificationStatuses().get(0)).isSameAs(phase3);
        assertThat(account.getQualificationStatuses().get(1)).satisfies(added -> {
            assertThat(added.getId()).isNull();
            assertThat(added.getAccount()).isSameAs(account);
            assertThat(added.getPhase()).isEqualTo(Phase.PHASE_4);
            assertThat(added.getQualified()).isFalse();
            assertThat(added.getReason()).isEqualTo("reason");
        });
    }

    private OrganisationAccount createAccountWithDetails(Long accountId) {
        OrganisationAccount account = createAccount(accountId, "accountName");
        account.setClassificationCodes(new ArrayList<>());
        account.setQualificationStatuses(new ArrayList<>(List.of(
                QualificationStatus.builder().id(10L).account(account).phase(Phase.PHASE_3).qualified(true).build(),
                QualificationStatus.builder().id(11L).account(account).phase(Phase.PHASE_4).qualified(true).build())));
        return account;
    }

    private OrganisationAccountPayload buildAccountDetails(String registrationNumber) {
        return OrganisationAccountPayload.builder()
                .registrationNumber(registrationNumber)
                .name("accountName")
                .competentAuthority(CompetentAuthorityEnum.ENGLAND)
                .address(buildAddressDTO())
                .codes(ClassificationCodes.builder().type(ClassificationType.SIC).codes(List.of("code")).build())
                .qualificationStatuses(List.of(
                        QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
                        QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(false).reason("reason").build()))
                .build();
    }

	private OrganisationAccount createAccount(Long accountId, String accountName) {
		return OrganisationAccount.builder()
			.id(accountId)
			.name(accountName)
			.registrationNumber("AB123456")
			.organisationId("orgId")
			.status(OrganisationAccountStatus.LIVE)
			.address(buildAddress())
			.build();
		}
    
    private CountyAddress buildAddress() {
		return CountyAddress.builder()
				.county("county")
				.line1("line1")
				.postcode("postcode")
				.city("city")
				.build();
	}
	
	private CountyAddressDTO buildAddressDTO() {
		return CountyAddressDTO.builder()
				.county("newCounty")
				.line1("newLine1")
				.postcode("newPostcode")
				.city("newCity")
				.build();
	}
}
