package uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.common.domain;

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
import uk.gov.esos.api.workflow.request.core.domain.RequestPayload;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ProgressUpdate1P4RequestPayload extends RequestPayload {
	
	private Boolean isDisaggregateUndertaking;

    //private ProgressUpdate1P4 progressUpdate1;

    @Builder.Default
    private Map<String, String> progressUpdate1SectionsCompleted = new HashMap<>();

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Builder.Default
    private Map<UUID, String> progressUpdate1Attachments = new HashMap<>();
}
