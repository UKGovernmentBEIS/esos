package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.config.OrganisationAccountUpdateProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateCreateValidationServiceTest {

    private static final Long ACCOUNT_ID = 1L;

    @Mock
    private RequestQueryService requestQueryService;

    private OrganisationAccountUpdateCreateValidationService service;

    @BeforeEach
    void setUp() {
        OrganisationAccountUpdateProperties properties = new OrganisationAccountUpdateProperties();
        properties.setMaxRequestsPerDay(50);
        service = new OrganisationAccountUpdateCreateValidationService(requestQueryService, properties);
    }

    @Test
    void validateDailyLimit_below_limit() {
        when(requestQueryService.countRequestsByAccountAndTypeCreatedBetween(eq(ACCOUNT_ID),
                eq(RequestType.ORGANISATION_ACCOUNT_UPDATE), any(), any())).thenReturn(49L);

        assertDoesNotThrow(() -> service.validateDailyLimit(ACCOUNT_ID));
    }

    @Test
    void validateDailyLimit_limit_reached() {
        when(requestQueryService.countRequestsByAccountAndTypeCreatedBetween(eq(ACCOUNT_ID),
                eq(RequestType.ORGANISATION_ACCOUNT_UPDATE), any(), any())).thenReturn(50L);

        BusinessException businessException = assertThrows(BusinessException.class,
                () -> service.validateDailyLimit(ACCOUNT_ID));

        assertThat(businessException.getErrorCode()).isEqualTo(ErrorCode.ORGANISATION_ACCOUNT_UPDATE_DAILY_LIMIT_REACHED);
    }

    @Test
    void validateDailyLimit_counts_today() {
        ArgumentCaptor<LocalDateTime> fromCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> toCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        when(requestQueryService.countRequestsByAccountAndTypeCreatedBetween(eq(ACCOUNT_ID),
                eq(RequestType.ORGANISATION_ACCOUNT_UPDATE), any(), any())).thenReturn(0L);

        LocalDate before = LocalDate.now();
        service.validateDailyLimit(ACCOUNT_ID);
        LocalDate after = LocalDate.now();

        verify(requestQueryService).countRequestsByAccountAndTypeCreatedBetween(eq(ACCOUNT_ID),
                eq(RequestType.ORGANISATION_ACCOUNT_UPDATE), fromCaptor.capture(), toCaptor.capture());
        assertThat(fromCaptor.getValue()).isIn(before.atStartOfDay(), after.atStartOfDay());
        assertThat(toCaptor.getValue()).isEqualTo(fromCaptor.getValue().plusDays(1));
    }
}
