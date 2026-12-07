package uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.submit.handler;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.submit.domain.ActionPlanP4ApplicationSubmitRequestTaskPayload;

@ExtendWith(MockitoExtension.class)
class ActionPlanP4ApplicationSubmitInitializerRequestTaskHandlerTest {

	@InjectMocks
    private ActionPlanP4ApplicationSubmitInitializerRequestTaskHandler handler;

    @Test
    void initializePayload() {
        final Request request = Request.builder()
                .build();

        final ActionPlanP4ApplicationSubmitRequestTaskPayload expected =
                ActionPlanP4ApplicationSubmitRequestTaskPayload.builder()
                        .payloadType(
                                RequestTaskPayloadType.ACTION_PLAN_P4_APPLICATION_SUBMIT_PAYLOAD)
                        .build();

        // Invoke
        RequestTaskPayload actual = handler.initializePayload(request);

        // Verify
        assertThat(actual)
                .isInstanceOf(ActionPlanP4ApplicationSubmitRequestTaskPayload.class)
                .isEqualTo(expected);
    }

    @Test
    void getRequestTaskTypes() {
        assertThat(handler.getRequestTaskTypes())
                .containsExactly(RequestTaskType.ACTION_PLAN_P4_APPLICATION_SUBMIT);
    }
}
