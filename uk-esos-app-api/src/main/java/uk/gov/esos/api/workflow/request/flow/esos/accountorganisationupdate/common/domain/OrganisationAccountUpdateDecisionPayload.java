package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganisationAccountUpdateDecisionPayload {

    @NotNull(message = "{organisationAccountUpdateDecision.decision.notEmpty}")
    private Decision decision;

    @NotBlank(message = "{organisationAccountUpdateDecision.reason.notEmpty}")
    @Size(max = 10000, message = "{organisationAccountUpdateDecision.reason.typeMismatch}")
    private String reason;
}
