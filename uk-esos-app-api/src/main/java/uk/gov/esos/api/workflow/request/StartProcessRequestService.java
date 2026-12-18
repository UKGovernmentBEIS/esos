package uk.gov.esos.api.workflow.request;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import uk.gov.esos.api.workflow.WorkflowTypeServiceDelegator;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.service.RequestCreateService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestIdGeneratorResolver;

import java.util.HashMap;
import java.util.Map;

import static uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus.IN_PROGRESS;

/**
 * Handler for starting a workflow process.
 */
@Component
@Log4j2
@RequiredArgsConstructor
public class StartProcessRequestService {

    private final WorkflowService workflowService;
    private final RequestCreateService requestCreateService;
    private final RequestIdGeneratorResolver requestIdGeneratorResolver;
    private final WorkflowTypeServiceDelegator workflowTypeServiceDelegator;

    public Request startProcess(RequestParams params) {
        String requestId = generateRequestId(params);

        Request request = createRequest(params.withRequestId(requestId));

        Map<String, Object> processVars = new HashMap<>();
        processVars.put(BpmnProcessConstants.REQUEST_ID, request.getId());
        processVars.put(BpmnProcessConstants.REQUEST_TYPE, request.getType().name());
        processVars.putAll(params.getProcessVars());

        String processInstanceId = workflowService.startProcessDefinition(request, processVars);
        log.info("Triggered {} process flow with id: {}", () -> request.getType().name(), () -> processInstanceId);

        setProcessToRequest(processInstanceId, request);

        return request;
    }

    public void reStartProcess(Request request) {
        Map<String, Object> processVars = new HashMap<>();
        processVars.put(BpmnProcessConstants.REQUEST_ID, request.getId());
        processVars.put(BpmnProcessConstants.REQUEST_TYPE, request.getType().name());

        request.setStatus(IN_PROGRESS);
        
        // Set the workflow engine based on the request type, since it might be different from the original one
        request.setEngine(workflowTypeServiceDelegator.getWorkflowEngineByType(request.getType().name()));
        
        String processInstanceId = workflowService.startProcessDefinition(request, processVars);
        log.info("Triggered {} process flow with id: {}", () -> request.getType().name(), () -> processInstanceId);

        setProcessToRequest(processInstanceId, request);
    }

    private Request createRequest(RequestParams params) {
        return requestCreateService.createRequest(params, IN_PROGRESS);
    }

    private void setProcessToRequest(String processInstanceId, Request request) {
        request.setProcessInstanceId(processInstanceId);
    }

    private String generateRequestId(RequestParams params) {
        return requestIdGeneratorResolver.get(params.getType()).generate(params);
    }
}
