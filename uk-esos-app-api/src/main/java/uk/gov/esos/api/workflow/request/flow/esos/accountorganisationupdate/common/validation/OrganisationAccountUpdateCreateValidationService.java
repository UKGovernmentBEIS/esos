package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.validation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.common.exception.BusinessException;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestQueryService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.config.OrganisationAccountUpdateProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrganisationAccountUpdateCreateValidationService {

    private final RequestQueryService requestQueryService;
    private final OrganisationAccountUpdateProperties organisationAccountUpdateProperties;

    public void validateDailyLimit(Long accountId) {
        final LocalDateTime from = LocalDate.now().atStartOfDay();
        final LocalDateTime to = from.plusDays(1);

        final long requestsCreatedToday = requestQueryService.countRequestsByAccountAndTypeCreatedBetween(
                accountId, RequestType.ORGANISATION_ACCOUNT_UPDATE, from, to);

        if (requestsCreatedToday >= organisationAccountUpdateProperties.getMaxRequestsPerDay()) {
            throw new BusinessException(ErrorCode.ORGANISATION_ACCOUNT_UPDATE_DAILY_LIMIT_REACHED);
        }
    }
}
