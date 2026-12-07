package uk.gov.esos.api.account.organisation.domain.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;

class QualificationStatusesMapperTest {

	private static final QualificationStatusesMapper mapper = Mappers.getMapper(QualificationStatusesMapper.class);

	@Test
	void toQualificationStatusList() {
		OrganisationAccount account = OrganisationAccount.builder().build();
		List<QualificationStatusDTO> statuses = List.of(
				QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
				QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(false).reason("phase4 reason").build());

		List<QualificationStatus> expected = List.of(
				QualificationStatus.builder().account(account).phase(Phase.PHASE_3).qualified(true).build(),
				QualificationStatus.builder().account(account).phase(Phase.PHASE_4).qualified(false).reason("phase4 reason").build());

		assertEquals(expected, mapper.toQualificationStatusList(statuses, account));
	}

	@Test
	void toQualificationStatusList_when_null() {
		assertNull(mapper.toQualificationStatusList(null, OrganisationAccount.builder().build()));
	}

	@Test
	void toQualificationStatusDTOList() {
		List<QualificationStatus> statuses = List.of(
				QualificationStatus.builder().phase(Phase.PHASE_3).qualified(false).reason("phase3 reason").build(),
				QualificationStatus.builder().phase(Phase.PHASE_4).qualified(true).build());

		List<QualificationStatusDTO> expected = List.of(
				QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(false).reason("phase3 reason").build(),
				QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build());

		assertEquals(expected, mapper.toQualificationStatusDTOList(statuses));
	}

	@Test
	void toQualificationStatusDTOList_when_null() {
		assertNull(mapper.toQualificationStatusDTOList(null));
	}
}
