package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestMetadataType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureAccountState;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.domain.PhaseWorkflowsClosureAccountProcessingRequestMetadata;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureAccountProcessingCreateRequestServiceTest {

    @InjectMocks
    private PhaseWorkflowsClosureAccountProcessingCreateRequestService service;

    @Mock
    private RequestService requestService;

    @Mock
    private StartProcessRequestService startProcessRequestService;

    @Test
    void createRequest() {
        final Long accountId = 1L;
        final String parentRequestId = "parentRequestId";
        final String parentRequestBusinessKey = "parentRequestBusinessKey";

        final PhaseWorkflowsClosureAccountState accountState =
                PhaseWorkflowsClosureAccountState.builder().build();

        final PhaseWorkflowsClosureRequestMetadata parentMetadata =
                PhaseWorkflowsClosureRequestMetadata.builder()
                        .accountStates(Map.of(accountId, accountState))
                        .build();

        final Request parentRequest = Request.builder()
                .metadata(parentMetadata)
                .build();

        when(requestService.findRequestById(parentRequestId))
                .thenReturn(parentRequest);

        // Invoke
        service.createRequest(accountId, parentRequestId, parentRequestBusinessKey);

        // Verify
        verify(requestService, times(1)).findRequestById(parentRequestId);

        final ArgumentCaptor<RequestParams> requestParamsCaptor =
                ArgumentCaptor.forClass(RequestParams.class);

        verify(startProcessRequestService, times(1)).startProcess(requestParamsCaptor.capture());

        final RequestParams requestParams = requestParamsCaptor.getValue();

        assertThat(requestParams.getType())
                .isEqualTo(RequestType.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING);
        assertThat(requestParams.getAccountId()).isEqualTo(accountId);

        final PhaseWorkflowsClosureAccountProcessingRequestMetadata metadata =
                (PhaseWorkflowsClosureAccountProcessingRequestMetadata)
                        requestParams.getRequestMetadata();

        assertThat(metadata.getType())
                .isEqualTo(RequestMetadataType.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING);
        assertThat(metadata.getParentRequestId())
                .isEqualTo(parentRequestId);
        assertThat(requestParams.getProcessVars())
                .containsEntry(BpmnProcessConstants.ACCOUNT_ID, accountId)
                .containsEntry(
                        BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_REQUEST_BUSINESS_KEY,
                        parentRequestBusinessKey)
                .containsEntry(
                        BpmnProcessConstants.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_STATE,
                        accountState);
    }
}
