package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.workflow.request.core.domain.RequestActionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrganisationAccountUpdateDecisionSubmittedRequestActionPayload extends RequestActionPayload {

    @NotNull
    @Valid
    private OrganisationAccountUpdateDecisionPayload decision;

    @NotNull
    @Valid
    private OrganisationAccountPayload updatedDetails;
}
