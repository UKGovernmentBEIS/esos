package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.utils;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.experimental.UtilityClass;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.common.domain.Phase;

@UtilityClass
public class QualificationStatusChangeUtils {

	public Set<Phase> getChangedQualificationPhases(
	        OrganisationAccountPayload original,
	        OrganisationAccountPayload updated,
	        boolean isChangedToQualified) {

	    return Arrays.stream(Phase.values())
	            .filter(phase -> isQualificationChanged(original, updated, phase))
	            .filter(phase -> getQualified(updated.getQualificationStatuses(), phase) == isChangedToQualified)
	            .collect(Collectors.toSet());
	}
	
	public boolean isQualificationChanged(OrganisationAccountPayload original, OrganisationAccountPayload updated, Phase phase) {
        return getQualified(original.getQualificationStatuses(), phase)
                != getQualified(updated.getQualificationStatuses(), phase);
    }

    private boolean getQualified(List<QualificationStatusDTO> qualificationStatuses, Phase phase) {
        if (qualificationStatuses == null) {
            return false;
        }
        return qualificationStatuses.stream()
                .filter(status -> phase == status.getPhase())
                .map(QualificationStatusDTO::getQualified)
                .findFirst()
                .orElse(false);
    }
}
