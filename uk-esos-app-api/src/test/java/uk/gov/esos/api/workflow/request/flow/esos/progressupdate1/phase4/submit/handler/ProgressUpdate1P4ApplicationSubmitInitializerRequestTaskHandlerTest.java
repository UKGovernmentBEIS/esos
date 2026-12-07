package uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.submit.handler;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.common.domain.ProgressUpdate1P4RequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.submit.domain.ProgressUpdate1P4ApplicationSubmitRequestTaskPayload;

@ExtendWith(MockitoExtension.class)
class ProgressUpdate1P4ApplicationSubmitInitializerRequestTaskHandlerTest {

	@InjectMocks
    private ProgressUpdate1P4ApplicationSubmitInitializerRequestTaskHandler handler;

    @Test
    void initializePayload() {
        final ProgressUpdate1P4RequestPayload payload =
                ProgressUpdate1P4RequestPayload.builder()
                        .payloadType(
                                RequestPayloadType.PROGRESS_UPDATE_1_P4_REQUEST_PAYLOAD)
                        .isDisaggregateUndertaking(true)
                        .build();

        final Request request = Request.builder()
                .payload(payload)
                .build();

        final ProgressUpdate1P4ApplicationSubmitRequestTaskPayload expected =
                ProgressUpdate1P4ApplicationSubmitRequestTaskPayload.builder()
                        .payloadType(
                                RequestTaskPayloadType.PROGRESS_UPDATE_1_P4_APPLICATION_SUBMIT_PAYLOAD)
                        .isDisaggregateUndertaking(true)
                        .build();

        // Invoke
        RequestTaskPayload actual = handler.initializePayload(request);

        // Verify
        assertThat(actual)
                .isInstanceOf(
                        ProgressUpdate1P4ApplicationSubmitRequestTaskPayload.class)
                .isEqualTo(expected);
    }

    @Test
    void initializePayload_whenDisaggregateUndertakingIsFalse() {
        final ProgressUpdate1P4RequestPayload payload =
                ProgressUpdate1P4RequestPayload.builder()
                        .payloadType(
                                RequestPayloadType.PROGRESS_UPDATE_1_P4_REQUEST_PAYLOAD)
                        .isDisaggregateUndertaking(false)
                        .build();

        final Request request = Request.builder()
                .payload(payload)
                .build();

        final ProgressUpdate1P4ApplicationSubmitRequestTaskPayload expected =
                ProgressUpdate1P4ApplicationSubmitRequestTaskPayload.builder()
                        .payloadType(
                                RequestTaskPayloadType.PROGRESS_UPDATE_1_P4_APPLICATION_SUBMIT_PAYLOAD)
                        .isDisaggregateUndertaking(false)
                        .build();

        // Invoke
        RequestTaskPayload actual = handler.initializePayload(request);

        // Verify
        assertThat(actual)
                .isInstanceOf(
                        ProgressUpdate1P4ApplicationSubmitRequestTaskPayload.class)
                .isEqualTo(expected);
    }

    @Test
    void getRequestTaskTypes() {
        assertThat(handler.getRequestTaskTypes())
                .containsExactly(
                        RequestTaskType.PROGRESS_UPDATE_1_P4_APPLICATION_SUBMIT);
    }
}
