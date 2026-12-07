package uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.common.handler;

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
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestCreateActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.common.domain.ActionPlanP4RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.common.domain.ActionPlanP4RequestPayload;

@Component
@RequiredArgsConstructor
public class ActionPlanP4SubmitApplicationCreateActionHandler implements RequestAccountCreateActionHandler<RequestCreateActionEmptyPayload> {
	
	private final StartProcessRequestService startProcessRequestService;

    @Override
    public String process(Long accountId, RequestCreateActionType type, RequestCreateActionEmptyPayload payload, AppUser appUser) {
        RequestParams requestParams = RequestParams.builder()
                .type(RequestType.ACTION_PLAN_P4)
                .accountId(accountId)
                .requestPayload(ActionPlanP4RequestPayload.builder()
                        .payloadType(RequestPayloadType.ACTION_PLAN_P4_REQUEST_PAYLOAD)
                        .operatorAssignee(appUser.getUserId())
                        .build())
                .requestMetadata(ActionPlanP4RequestMetadata.builder()
                        .type(RequestMetadataType.ACTION_PLAN_P4)
                        .phase(Phase.PHASE_4)
                        .build())
                .build();

        final Request request = startProcessRequestService.startProcess(requestParams);

        return request.getId();
    }

    @Override
    public RequestCreateActionType getType() {
        return RequestCreateActionType.ACTION_PLAN_P4;
    }
}
