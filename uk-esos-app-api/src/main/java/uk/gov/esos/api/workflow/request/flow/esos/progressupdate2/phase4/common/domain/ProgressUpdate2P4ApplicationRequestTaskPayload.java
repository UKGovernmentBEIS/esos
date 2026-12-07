package uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.common.domain;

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

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressUpdate2P4ApplicationRequestTaskPayload extends RequestTaskPayload {

	private Boolean isDisaggregateUndertaking;

    //private ProgressUpdate2P4 progressUpdate2;

    @Builder.Default
    private Map<String, String> progressUpdate2SectionsCompleted = new HashMap<>();

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Builder.Default
    private Map<UUID, String> progressUpdate2Attachments = new HashMap<>();

    @Override
    public Map<UUID, String> getAttachments() {
        return getProgressUpdate2Attachments();
    }
}
