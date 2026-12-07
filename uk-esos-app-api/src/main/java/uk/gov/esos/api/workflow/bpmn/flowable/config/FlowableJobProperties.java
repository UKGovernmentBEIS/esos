package uk.gov.esos.api.workflow.bpmn.flowable.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "flowable-job")
@Data
class FlowableJobProperties {
    private int corePoolSize = 4;
    private int maxPoolSize = 4;
    private int queueCapacity = 100;
}
