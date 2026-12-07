package uk.gov.esos.api.workflow.bpmn.camunda.handler.rde;

import lombok.RequiredArgsConstructor;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.rde.service.RdeTerminatedService;

@Service
@RequiredArgsConstructor
public class RdeTerminatedHandler implements JavaDelegate {

    private final RdeTerminatedService service;

    @Override
    public void execute(DelegateExecution execution) {
        
        execution.removeVariable(BpmnProcessConstants.RDE_EXPIRATION_DATE);
        execution.removeVariable(BpmnProcessConstants.RDE_FIRST_REMINDER_DATE);
        execution.removeVariable(BpmnProcessConstants.RDE_SECOND_REMINDER_DATE);
        execution.removeVariable(BpmnProcessConstants.RDE_OUTCOME);

        service.terminate((String) execution.getVariable(BpmnProcessConstants.REQUEST_ID));
    }
}
