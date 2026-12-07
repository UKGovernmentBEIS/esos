package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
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
public class PhaseWorkflowsClosureRequestMetadata extends RequestMetadata {

	// Should be in metadata since request payload is deleted after execution
	@Builder.Default
    private Map<Long, PhaseWorkflowsClosureAccountState> accountStates = new HashMap<>();
	
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Integer getTotalAccounts() {
        return accountStates.size();
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Long getFailedAccounts() {
        return accountStates.values().stream()
        		.filter(acc -> !acc.isSucceeded())
                .count();
    }
}
