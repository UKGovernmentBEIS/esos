package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.handler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.workflow.request.WorkflowService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionType;
import uk.gov.esos.api.workflow.request.core.service.RequestTaskService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain.OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static uk.gov.esos.api.workflow.request.flow.common.constants.BpmnProcessConstants.APPLICATION_APPROVED;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateSubmitDecisionActionHandlerTest {

    @InjectMocks
    private OrganisationAccountUpdateSubmitDecisionActionHandler handler;

    @Mock
    private RequestTaskService requestTaskService;

    @Mock
    private WorkflowService workflowService;

    @ParameterizedTest
    @EnumSource(Decision.class)
    void process(Decision decision) {
        final Long requestTaskId = 1L;
        final String processTaskId = "processTaskId";
        final OrganisationAccountUpdateRequestPayload requestPayload = OrganisationAccountUpdateRequestPayload.builder()
                .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                .build();
        final RequestTask requestTask = RequestTask.builder()
                .request(Request.builder().id("ACU00015-1").payload(requestPayload).build())
                .processTaskId(processTaskId)
                .build();
        final OrganisationAccountUpdateDecisionPayload decisionPayload = OrganisationAccountUpdateDecisionPayload.builder()
                .decision(decision)
                .reason("reason")
                .build();
        final OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload actionPayload =
                OrganisationAccountUpdateSubmitDecisionRequestTaskActionPayload.builder()
                        .payloadType(RequestTaskActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_DECISION_PAYLOAD)
                        .decision(decisionPayload)
                        .build();

        when(requestTaskService.findTaskById(requestTaskId)).thenReturn(requestTask);

        handler.process(requestTaskId, RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_REVIEW_SUBMIT_DECISION,
                AppUser.builder().build(), actionPayload);

        assertThat(requestPayload.getDecision()).isEqualTo(decisionPayload);
        verify(workflowService, times(1)).completeTask(processTaskId,
                Map.of(APPLICATION_APPROVED, decision == Decision.APPROVED));
    }

    @Test
    void getTypes() {
        assertThat(handler.getTypes()).containsExactly(RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_REVIEW_SUBMIT_DECISION);
    }
}
