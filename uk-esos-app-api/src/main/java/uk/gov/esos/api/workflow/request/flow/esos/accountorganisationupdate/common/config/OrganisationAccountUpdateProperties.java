package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.config;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "organisation-account-update")
@Getter
@Setter
public class OrganisationAccountUpdateProperties {

    @Positive
    private int maxRequestsPerDay = 50;
}
