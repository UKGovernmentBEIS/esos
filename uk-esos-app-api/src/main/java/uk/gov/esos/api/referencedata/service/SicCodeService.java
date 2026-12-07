package uk.gov.esos.api.referencedata.service;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.ClassificationType;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.referencedata.domain.SicCode;
import uk.gov.esos.api.referencedata.repository.SicCodeRepository;

@Service("sicCodeService")
public class SicCodeService implements ReferenceDataService<SicCode> {

	private final SicCodeRepository sicCodeRepository;

	public SicCodeService(SicCodeRepository sicCodeRepository) {
		this.sicCodeRepository = sicCodeRepository;
	}

	@Override
	public List<SicCode> getReferenceData() {
		return sicCodeRepository.findAll();
	}

	/**
	 * Returns the provided codes that do not exist in the SIC code reference data.
	 * All codes are checked with a single query. Order is kept and duplicates are removed.
	 *
	 * @param codes the SIC codes to check
	 * @return the invalid SIC codes, empty if all are valid
	 */
	public List<String> getInvalidSicCodes(Collection<String> codes) {
		if (codes == null || codes.isEmpty()) {
			return List.of();
		}
		final Set<String> existingCodes = sicCodeRepository.findExistingCodes(codes);
		return codes.stream()
				.filter(code -> !existingCodes.contains(code))
				.distinct()
				.toList();
	}

	/**
	 * Validates that all codes of a SIC classification exist in the SIC code reference data.
	 * Classifications of other types are not validated.
	 *
	 * @param classificationCodes the classification codes
	 */
	public void validateSicCodes(ClassificationCodes classificationCodes) {
		if (classificationCodes != null && ClassificationType.SIC.equals(classificationCodes.getType())) {
			List<String> invalidSicCodes = getInvalidSicCodes(classificationCodes.getCodes());
			if (!invalidSicCodes.isEmpty()) {
				throw new BusinessException(ErrorCode.INVALID_SIC_CODES, invalidSicCodes.toArray());
			}
		}
	}
}
