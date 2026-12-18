package uk.gov.esos.api.workflow.request;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.WorkflowEngineType;
import uk.gov.esos.api.workflow.WorkflowTypeServiceDelegator;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestCreateService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestIdGenerator;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestIdGeneratorResolver;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus.IN_PROGRESS;

@ExtendWith(MockitoExtension.class)
class StartProcessRequestServiceTest {

    @Mock
    private RequestCreateService requestCreateService;

    @Mock
    private WorkflowService workflowService;

    @Mock
    private RequestIdGeneratorResolver requestIdGeneratorResolver;
    
    @Mock
    private WorkflowTypeServiceDelegator workflowTypeServiceDelegator;

    @Test
    void startProcess() {
        final String requestId = "1";
        final RequestType requestType = RequestType.ORGANISATION_ACCOUNT_OPENING;
        final RequestParams params = RequestParams.builder()
                .type(requestType)
                .accountId(1L)
                .processVars(Map.of(
                		"proccVar1", "processVar1Val"
                		))
                .build();
        final String processInstanceId = "prInstanceId";

        RequestIdGenerator requestIdGenerator = Mockito.mock(RequestIdGenerator.class);
        when(requestIdGeneratorResolver.get(requestType)).thenReturn(requestIdGenerator);
        when(requestIdGenerator.generate(params)).thenReturn(requestId);

        Request request = Request.builder().id(requestId).type(requestType).build();

        when(requestCreateService.createRequest(params.withRequestId(requestId), IN_PROGRESS))
            .thenReturn(request);

        Map<String, Object> processVars = new HashMap<>();
        processVars.put(BpmnProcessConstants.REQUEST_ID, requestId);
        processVars.put(BpmnProcessConstants.REQUEST_TYPE, requestType.name());
        processVars.putAll(params.getProcessVars());

        when(workflowService.startProcessDefinition(request, processVars))
            .thenReturn(processInstanceId);
        
        StartProcessRequestService service = new StartProcessRequestService(
                workflowService,
                requestCreateService,
                requestIdGeneratorResolver,
                workflowTypeServiceDelegator
        );

        Request result = service.startProcess(params);

        //assert
        assertThat(result.getId()).isEqualTo(requestId);
        assertThat(result.getProcessInstanceId()).isEqualTo(processInstanceId);
        // Verify
        verify(requestIdGeneratorResolver, times(1)).get(requestType);
        verify(requestIdGenerator, times(1)).generate(params);
        verify(requestCreateService, times(1)).createRequest(params.withRequestId(requestId), IN_PROGRESS);
        verify(workflowService, times(1)).startProcessDefinition(request, processVars);
        assertThat(result.getProcessInstanceId()).isEqualTo(processInstanceId);
    }

    @Test
    void reStartProcess() {
        final String requestId = "1";
        final RequestType requestType = RequestType.ORGANISATION_ACCOUNT_OPENING;
        final String processInstanceId = "prInstanceId";

        Request request = Request.builder()
                .id(requestId)
                .type(requestType)
                .processInstanceId("previousInstanceId")
                .status(RequestStatus.COMPLETED)
                .build();

        Map<String, Object> processVars = new HashMap<>();
        processVars.put(BpmnProcessConstants.REQUEST_ID, request.getId());
        processVars.put(BpmnProcessConstants.REQUEST_TYPE, request.getType().name());

        when(workflowTypeServiceDelegator.getWorkflowEngineByType(requestType.name()))
                .thenReturn(WorkflowEngineType.FLOWABLE);

        when(workflowService.startProcessDefinition(request, processVars))
                .thenReturn(processInstanceId);

        StartProcessRequestService service = new StartProcessRequestService(
                workflowService,
                requestCreateService,
                requestIdGeneratorResolver,
                workflowTypeServiceDelegator
        );

        service.reStartProcess(request);

        verify(workflowService, times(1))
                .startProcessDefinition(request, processVars);

        verify(workflowTypeServiceDelegator, times(1))
                .getWorkflowEngineByType(requestType.name());

        assertThat(request.getProcessInstanceId()).isEqualTo(processInstanceId);
        assertThat(request.getStatus()).isEqualTo(IN_PROGRESS);
        assertThat(request.getEngine()).isEqualTo(WorkflowEngineType.FLOWABLE);
    }
}
