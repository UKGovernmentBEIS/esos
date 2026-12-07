package uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase3.common.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uk.gov.esos.api.workflow.request.flow.common.domain.ReportingRequestMetadata;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
public class ActionPlanP3RequestMetadata extends ReportingRequestMetadata {

}
