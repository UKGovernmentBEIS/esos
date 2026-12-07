package uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.submit.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.common.domain.NotificationOfComplianceP4ApplicationRequestTaskPayload;

@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload extends NotificationOfComplianceP4ApplicationRequestTaskPayload  {

}
