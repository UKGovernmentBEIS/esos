package uk.gov.esos.api.account.organisation.service;

import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.account.organisation.domain.ClassificationCode;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.account.organisation.domain.transform.ClassificationCodesMapper;
import uk.gov.esos.api.account.organisation.domain.transform.QualificationStatusesMapper;
import uk.gov.esos.api.account.service.validator.AccountStatus;
import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.transform.CountyAddressMapper;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateService {

	private final OrganisationAccountQueryService queryService;
	private final OrganisationAccountValidationService validationService;
	private static final CountyAddressMapper countyAddressMapper = Mappers.getMapper(CountyAddressMapper.class);
	private static final QualificationStatusesMapper qualificationStatusesMapper = Mappers.getMapper(QualificationStatusesMapper.class);

    @Transactional
    @AccountStatus(expression = "{#status == 'LIVE'}")
    public void updateOrganisationAccountDetails(Long accountId, OrganisationAccountPayload accountDetails) {
        OrganisationAccount account = queryService.getAccountById(accountId);

        updateRegistrationNumber(account, accountDetails.getRegistrationNumber());
        updateQualificationStatuses(account, accountDetails.getQualificationStatuses());
        account.setName(accountDetails.getName());
        account.setLocation(accountDetails.getCompetentAuthority());
        account.setAddress(countyAddressMapper.toCountyAddress(accountDetails.getAddress()));
        updateClassificationCodes(account, accountDetails.getCodes());
    }

    private void updateClassificationCodes(OrganisationAccount account, ClassificationCodes codes) {
        validationService.validateSicCodes(codes);
        List<ClassificationCode> existingCodes = account.getClassificationCodes();
        existingCodes.clear();
        ClassificationCodesMapper.toClassificationCodeList(codes, account).forEach(existingCodes::add);
    }

    private void updateRegistrationNumber(OrganisationAccount account, String registrationNumber) {
        String newRegistrationNumber = StringUtils.trimToNull(registrationNumber);
        // unchanged: skip, no need to check Companies House again
        if (Objects.equals(StringUtils.trimToNull(account.getRegistrationNumber()), newRegistrationNumber)) {
            return;
        }
        // a removed registration number (null) is skipped by the check
        validationService.validateActiveAccountRegistrationNumberExistenceForUpdate(newRegistrationNumber);
        account.setRegistrationNumber(newRegistrationNumber);
    }

    /**
     * Updated in place by phase: (account_id, phase) is unique, so clearing and re-adding would
     * insert the new rows before the orphans are deleted.
     */
    private void updateQualificationStatuses(OrganisationAccount account, List<QualificationStatusDTO> qualificationStatuses) {
        if (qualificationStatuses == null) {
            return;
        }
        qualificationStatuses.forEach(statusDTO -> account.getQualificationStatuses().stream()
                .filter(status -> status.getPhase() == statusDTO.getPhase())
                .findFirst()
                .ifPresentOrElse(status -> {
                            status.setQualified(statusDTO.getQualified());
                            status.setReason(statusDTO.getReason());
                        },
                        () -> account.getQualificationStatuses()
                                .add(qualificationStatusesMapper.toQualificationStatus(statusDTO, account))));
    }
}
