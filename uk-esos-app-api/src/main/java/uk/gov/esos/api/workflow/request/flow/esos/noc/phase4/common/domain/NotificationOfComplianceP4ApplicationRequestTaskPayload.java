package uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.common.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.dto.AccountOriginatedData;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationOfComplianceP4ApplicationRequestTaskPayload extends RequestTaskPayload {

	//private NocP4 noc;

    private AccountOriginatedData accountOriginatedData;

    @Builder.Default
    private Map<String, String> nocSectionsCompleted = new HashMap<>();

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Builder.Default
    private Map<UUID, String> nocAttachments = new HashMap<>();

    @Override
    public Map<UUID, String> getAttachments() {
        return getNocAttachments();
    }
}
