package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.config;

import java.time.LocalDate;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "phase-workflow-closure")
@Getter
@Setter
public class PhaseWorkflowClosureConfig {

	private LocalDate phase3TriggerDate;
}
