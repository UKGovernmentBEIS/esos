package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * should be serializable to be set as bpmn variable during a process.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhaseWorkflowsClosureAccountState implements Serializable {

	@Serial
    private static final long serialVersionUID = 1L;

    private boolean succeeded;

    @Builder.Default
    private List<String> errors = new ArrayList<>();
}
