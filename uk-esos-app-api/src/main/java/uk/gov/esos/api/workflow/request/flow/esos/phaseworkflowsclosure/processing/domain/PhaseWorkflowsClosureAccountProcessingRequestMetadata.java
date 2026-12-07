package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uk.gov.esos.api.workflow.request.core.domain.RequestMetadata;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PhaseWorkflowsClosureAccountProcessingRequestMetadata extends RequestMetadata {

	private String parentRequestId;
}
