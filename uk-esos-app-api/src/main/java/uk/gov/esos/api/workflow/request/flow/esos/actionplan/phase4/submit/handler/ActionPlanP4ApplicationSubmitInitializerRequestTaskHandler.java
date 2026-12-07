package uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.submit.handler;

import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.core.service.InitializeRequestTaskHandler;
import uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.submit.domain.ActionPlanP4ApplicationSubmitRequestTaskPayload;

@Service
@RequiredArgsConstructor
public class ActionPlanP4ApplicationSubmitInitializerRequestTaskHandler implements InitializeRequestTaskHandler {

	@Override
    public RequestTaskPayload initializePayload(Request request) {

		//TODO adapt for re-initialization
        return ActionPlanP4ApplicationSubmitRequestTaskPayload.builder()
                .payloadType(RequestTaskPayloadType.ACTION_PLAN_P4_APPLICATION_SUBMIT_PAYLOAD).build();
    }

    @Override
    public Set<RequestTaskType> getRequestTaskTypes() {
        return Set.of(RequestTaskType.ACTION_PLAN_P4_APPLICATION_SUBMIT);
    }
}
