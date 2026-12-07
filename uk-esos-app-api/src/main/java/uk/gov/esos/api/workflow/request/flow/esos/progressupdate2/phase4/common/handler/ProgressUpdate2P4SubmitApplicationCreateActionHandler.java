package uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.common.handler;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestMetadataType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.actionhandler.RequestAccountCreateActionHandler;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.common.domain.ProgressUpdate2RequestCreateActionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.common.domain.ProgressUpdate2P4RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.common.domain.ProgressUpdate2P4RequestPayload;

@Component
@RequiredArgsConstructor
public class ProgressUpdate2P4SubmitApplicationCreateActionHandler implements RequestAccountCreateActionHandler<ProgressUpdate2RequestCreateActionPayload> {

	private final StartProcessRequestService startProcessRequestService;

    @Override
    public String process(Long accountId, RequestCreateActionType type, ProgressUpdate2RequestCreateActionPayload payload, AppUser appUser) {
        RequestParams requestParams = RequestParams.builder()
                .type(RequestType.PROGRESS_UPDATE_2_P4)
                .accountId(accountId)
                .requestPayload(ProgressUpdate2P4RequestPayload.builder()
                        .payloadType(RequestPayloadType.PROGRESS_UPDATE_2_P4_REQUEST_PAYLOAD)
                        .operatorAssignee(appUser.getUserId())
                        .isDisaggregateUndertaking(payload.getIsDisaggregateUndertaking())
                        .build())
                .requestMetadata(ProgressUpdate2P4RequestMetadata.builder()
                        .type(RequestMetadataType.PROGRESS_UPDATE_2_P4)
                        .phase(Phase.PHASE_4)
                        .build())
                .build();

        final Request request = startProcessRequestService.startProcess(requestParams);

        return request.getId();
    }

    @Override
    public RequestCreateActionType getType() {
        return RequestCreateActionType.PROGRESS_UPDATE_2_P4;
    }
}
