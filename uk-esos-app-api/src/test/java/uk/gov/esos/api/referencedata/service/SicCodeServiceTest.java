package uk.gov.esos.api.referencedata.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.ClassificationType;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.referencedata.domain.SicCode;
import uk.gov.esos.api.referencedata.repository.SicCodeRepository;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SicCodeServiceTest {

    @InjectMocks
    private SicCodeService sicCodeService;

    @Mock
    private SicCodeRepository sicCodeRepository;

    @Test
    void getReferenceData() {
        when(sicCodeRepository.findAll()).thenReturn(List.of(
                SicCode.builder().code("01110").name("01110_name").build(),
                SicCode.builder().code("99000").name("99000_name").build()));

        List<SicCode> sicCodes = sicCodeService.getReferenceData();

        assertThat(sicCodes)
                .hasSize(2)
                .extracting(SicCode::getCode)
                .containsOnly("01110", "99000");
        verify(sicCodeRepository, times(1)).findAll();
    }

    @Test
    void getInvalidSicCodes_all_valid() {
        List<String> codes = List.of("01110", "99000");
        when(sicCodeRepository.findExistingCodes(codes)).thenReturn(Set.of("01110", "99000"));

        assertThat(sicCodeService.getInvalidSicCodes(codes)).isEmpty();
        verify(sicCodeRepository, times(1)).findExistingCodes(codes);
    }

    @Test
    void getInvalidSicCodes_mixed_keeps_order_and_removes_duplicates() {
        List<String> codes = List.of("12345", "01110", "abc", "12345");
        when(sicCodeRepository.findExistingCodes(codes)).thenReturn(Set.of("01110"));

        assertThat(sicCodeService.getInvalidSicCodes(codes)).containsExactly("12345", "abc");
    }

    @Test
    void getInvalidSicCodes_empty() {
        assertThat(sicCodeService.getInvalidSicCodes(List.of())).isEmpty();
        assertThat(sicCodeService.getInvalidSicCodes(null)).isEmpty();
        verifyNoInteractions(sicCodeRepository);
    }

    @Test
    void validateSicCodes_valid() {
        List<String> sicCodes = List.of("01110");
        ClassificationCodes classificationCodes = ClassificationCodes.builder()
                .type(ClassificationType.SIC).codes(sicCodes).build();
        when(sicCodeRepository.findExistingCodes(sicCodes)).thenReturn(Set.of("01110"));

        sicCodeService.validateSicCodes(classificationCodes);

        verify(sicCodeRepository, times(1)).findExistingCodes(sicCodes);
    }

    @Test
    void validateSicCodes_invalid() {
        List<String> sicCodes = List.of("01110", "12345", "abc");
        ClassificationCodes classificationCodes = ClassificationCodes.builder()
                .type(ClassificationType.SIC).codes(sicCodes).build();
        when(sicCodeRepository.findExistingCodes(sicCodes)).thenReturn(Set.of("01110"));

        BusinessException be = assertThrows(BusinessException.class, () -> sicCodeService.validateSicCodes(classificationCodes));

        assertEquals(ErrorCode.INVALID_SIC_CODES, be.getErrorCode());
        assertThat(be.getData()).containsExactly("12345", "abc");
    }

    @Test
    void validateSicCodes_other_type_not_validated() {
        ClassificationCodes classificationCodes = ClassificationCodes.builder()
                .type(ClassificationType.OTHER).otherTypeName("NACE").codes(List.of("A.01")).build();

        sicCodeService.validateSicCodes(classificationCodes);

        verifyNoInteractions(sicCodeRepository);
    }

    @Test
    void validateSicCodes_null() {
        sicCodeService.validateSicCodes(null);

        verifyNoInteractions(sicCodeRepository);
    }
}
