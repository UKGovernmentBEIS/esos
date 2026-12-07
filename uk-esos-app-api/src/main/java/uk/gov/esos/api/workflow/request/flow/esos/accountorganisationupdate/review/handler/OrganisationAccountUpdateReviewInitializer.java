package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.handler;

import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.core.service.InitializeRequestTaskHandler;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain.OrganisationAccountUpdateReviewRequestTaskPayload;

import java.util.Set;

@Service
public class OrganisationAccountUpdateReviewInitializer implements InitializeRequestTaskHandler {

    @Override
    public RequestTaskPayload initializePayload(Request request) {
        OrganisationAccountUpdateRequestPayload requestPayload = (OrganisationAccountUpdateRequestPayload) request.getPayload();

        return OrganisationAccountUpdateReviewRequestTaskPayload.builder()
                .payloadType(RequestTaskPayloadType.ORGANISATION_ACCOUNT_UPDATE_REVIEW_PAYLOAD)
                .originalDetails(requestPayload.getOriginalDetails())
                .updatedDetails(requestPayload.getUpdatedDetails())
                .build();
    }

    @Override
    public Set<RequestTaskType> getRequestTaskTypes() {
        return Set.of(RequestTaskType.ORGANISATION_ACCOUNT_UPDATE_REVIEW);
    }
}
