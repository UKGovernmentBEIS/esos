package uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.submit.handler;

import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.core.service.InitializeRequestTaskHandler;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.common.domain.ProgressUpdate2P4RequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.submit.domain.ProgressUpdate2P4ApplicationSubmitRequestTaskPayload;

@Service
@RequiredArgsConstructor
public class ProgressUpdate2P4ApplicationSubmitInitializerRequestTaskHandler implements InitializeRequestTaskHandler {

    @Override
    public RequestTaskPayload initializePayload(Request request) {

        ProgressUpdate2P4RequestPayload payload = (ProgressUpdate2P4RequestPayload) request.getPayload();

        return ProgressUpdate2P4ApplicationSubmitRequestTaskPayload.builder()
                .isDisaggregateUndertaking(payload.getIsDisaggregateUndertaking())
                // TODO initialize measures properly from PU1
//                .progressUpdate2(ProgressUpdate2P4.builder()
//                        .progressUpdate2P3MeasuresUpdate(ProgressUpdate2P3MeasuresUpdate.builder()
//                                .build())
//                        .build())
                .payloadType(RequestTaskPayloadType.PROGRESS_UPDATE_2_P4_APPLICATION_SUBMIT_PAYLOAD)
                .build();
    }


    @Override
    public Set<RequestTaskType> getRequestTaskTypes() {
        return Set.of(RequestTaskType.PROGRESS_UPDATE_2_P4_APPLICATION_SUBMIT);
    }
}
