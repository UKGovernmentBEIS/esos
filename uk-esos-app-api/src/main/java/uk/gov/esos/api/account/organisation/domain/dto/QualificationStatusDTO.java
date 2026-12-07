package uk.gov.esos.api.account.organisation.domain.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.dto.validation.SpELExpression;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SpELExpression(expression = "{(#qualified == false) == (#reason != null && !(#reason.trim().isEmpty()))}",
        message = "account.organisation.qualificationStatus.reason")
public class QualificationStatusDTO {

    @NotNull(message = "{account.organisation.qualificationStatus.phase.notEmpty}")
    private Phase phase;

    @NotNull(message = "{account.organisation.qualificationStatus.qualified.notEmpty}")
    private Boolean qualified;

    @Size(max = 10000, message = "{account.organisation.qualificationStatus.reason.typeMismatch}")
    private String reason;
}
