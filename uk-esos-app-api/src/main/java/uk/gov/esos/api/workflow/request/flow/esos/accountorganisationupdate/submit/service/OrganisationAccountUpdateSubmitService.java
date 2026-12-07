package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountValidationService;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateOutcome;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.utils.QualificationStatusChangeUtils;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateApplicationRequestTaskPayload;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateSubmitService {

    private final OrganisationAccountUpdateValidationService validationService;
    private final OrganisationAccountValidationService organisationAccountValidationService;

    public OrganisationAccountUpdateOutcome submit(RequestTask requestTask) {
        OrganisationAccountUpdateRequestPayload requestPayload =
                (OrganisationAccountUpdateRequestPayload) requestTask.getRequest().getPayload();
        OrganisationAccountUpdateApplicationRequestTaskPayload taskPayload =
                (OrganisationAccountUpdateApplicationRequestTaskPayload) requestTask.getPayload();

        final OrganisationAccountPayload originalDetails = requestPayload.getOriginalDetails();
        final OrganisationAccountPayload updatedDetails = taskPayload.getUpdatedDetails();

        validateSubmission(originalDetails, updatedDetails);

        // Update request payload - the task payload is deleted when the task completes
        requestPayload.setUpdatedDetails(updatedDetails);

        return resolveOutcome(originalDetails, updatedDetails);
    }

    private void validateSubmission(OrganisationAccountPayload originalDetails, OrganisationAccountPayload updatedDetails) {
        // not validated on save, so drafts may be partial
        validationService.validateUpdatedDetails(updatedDetails);
        validateHasChanges(originalDetails, updatedDetails);
        organisationAccountValidationService.validateSicCodes(updatedDetails.getCodes());
        validateRegistrationNumberAvailable(originalDetails, updatedDetails);
    }

    private OrganisationAccountUpdateOutcome resolveOutcome(OrganisationAccountPayload originalDetails,
                                                            OrganisationAccountPayload updatedDetails) {
        return isEssentialChange(originalDetails, updatedDetails)
                ? OrganisationAccountUpdateOutcome.REVIEW_REQUIRED
                : OrganisationAccountUpdateOutcome.DIRECT_APPLY;
    }


    private void validateHasChanges(OrganisationAccountPayload originalDetails, OrganisationAccountPayload updatedDetails) {
        if (Objects.equals(originalDetails, updatedDetails)) {
            throw new BusinessException(ErrorCode.ORGANISATION_ACCOUNT_UPDATE_NO_CHANGES);
        }
    }


    private void validateRegistrationNumberAvailable(OrganisationAccountPayload originalDetails,
                                                     OrganisationAccountPayload updatedDetails) {
        String newRegistrationNumber = StringUtils.trimToNull(updatedDetails.getRegistrationNumber());
        if (newRegistrationNumber != null && isRegistrationNumberChanged(originalDetails, updatedDetails)) {
            organisationAccountValidationService.validateActiveAccountRegistrationNumberExistence(newRegistrationNumber);
        }
    }


    /**
     * Essential fields: registered at Companies House (i.e. has a CRN), the CRN itself,
     * and the Phase 3 / Phase 4 qualification statuses.
     */
    private boolean isEssentialChange(OrganisationAccountPayload original, OrganisationAccountPayload updated) {
        return isRegistrationNumberChanged(original, updated)
                || QualificationStatusChangeUtils.isQualificationChanged(original, updated, Phase.PHASE_3)
                || QualificationStatusChangeUtils.isQualificationChanged(original, updated, Phase.PHASE_4);
    }

    private boolean isRegistrationNumberChanged(OrganisationAccountPayload original, OrganisationAccountPayload updated) {
        return !Objects.equals(StringUtils.trimToNull(original.getRegistrationNumber()),
                StringUtils.trimToNull(updated.getRegistrationNumber()));
    }

}
