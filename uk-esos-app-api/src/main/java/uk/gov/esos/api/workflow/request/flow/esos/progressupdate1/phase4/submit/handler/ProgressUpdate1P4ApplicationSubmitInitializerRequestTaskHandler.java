package uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.submit.handler;

import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.core.service.InitializeRequestTaskHandler;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.common.domain.ProgressUpdate1P4RequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.submit.domain.ProgressUpdate1P4ApplicationSubmitRequestTaskPayload;

@Service
@RequiredArgsConstructor
public class ProgressUpdate1P4ApplicationSubmitInitializerRequestTaskHandler implements InitializeRequestTaskHandler {

    @Override
    public RequestTaskPayload initializePayload(Request request) {

        ProgressUpdate1P4RequestPayload payload = (ProgressUpdate1P4RequestPayload) request.getPayload();

        // TODO adapt for re-initialization

        return ProgressUpdate1P4ApplicationSubmitRequestTaskPayload.builder()
                .isDisaggregateUndertaking(payload.getIsDisaggregateUndertaking())
                // TODO initialize properly from action plan
                //.progressUpdate1()
                .payloadType(RequestTaskPayloadType.PROGRESS_UPDATE_1_P4_APPLICATION_SUBMIT_PAYLOAD)
                .build();
    }


    @Override
    public Set<RequestTaskType> getRequestTaskTypes() {
        return Set.of(RequestTaskType.PROGRESS_UPDATE_1_P4_APPLICATION_SUBMIT);
    }
}
