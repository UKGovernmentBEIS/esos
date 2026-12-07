package uk.gov.esos.api.workflow.request.flow.esos.noc.common.service;

import org.springframework.stereotype.Service;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.domain.ReportingRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestIdGenerator;
import java.util.List;

@Service
public class NotificationOfComplianceSubmitRequestIdGenerator implements RequestIdGenerator {

    @Override
    public String generate(RequestParams params) {
        Long accountId = params.getAccountId();
        ReportingRequestMetadata metaData = (ReportingRequestMetadata) params.getRequestMetadata();
        Phase phase = metaData.getPhase();

        return String.format("%s%06d-%s", getPrefix(), accountId, phase.getCode());
    }

    @Override
    public List<RequestType> getTypes() {
        return List.of(RequestType.NOTIFICATION_OF_COMPLIANCE_P3, RequestType.NOTIFICATION_OF_COMPLIANCE_P4);
    }

    @Override
    public String getPrefix() {
        return "NOC";
    }
}
