package uk.gov.esos.api.workflow.request.flow.esos.noc.phase3.submit.transform;

import org.mapstruct.Mapper;

import uk.gov.esos.api.common.transform.MapperConfig;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.reporting.noc.phase3.domain.NocP3Container;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase3.common.domain.NotificationOfComplianceP3RequestPayload;

@Mapper(componentModel = "spring", config = MapperConfig.class)
public interface NotificationOfComplianceP3SubmitMapper {

    NocP3Container toNocP3Container(NotificationOfComplianceP3RequestPayload requestPayload, Phase phase);
}
