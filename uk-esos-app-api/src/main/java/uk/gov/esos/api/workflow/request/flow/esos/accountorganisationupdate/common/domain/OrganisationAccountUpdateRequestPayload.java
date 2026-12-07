package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.workflow.request.core.domain.RequestPayload;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrganisationAccountUpdateRequestPayload extends RequestPayload {
    private OrganisationAccountPayload originalDetails;
    private OrganisationAccountPayload updatedDetails;
    private OrganisationAccountUpdateDecisionPayload decision;
}