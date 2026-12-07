package uk.gov.esos.api.workflow.request.core.domain.enumeration;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RequestTaskTypeTest {

    @Test
    void getSupportingRequestTaskTypes() {
        Set<RequestTaskType> expectedRequestTaskTypes = Set.of(
            RequestTaskType.NOTIFICATION_OF_COMPLIANCE_P3_APPLICATION_EDIT
        );

        assertEquals(expectedRequestTaskTypes, RequestTaskType.getSupportingRequestTaskTypes());
    }

    @Test
    void organisationAccountUpdateApplication_allowsSubmitSaveAndCancel() {
        List<RequestTaskActionType> allowedActions =
                RequestTaskType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION.getAllowedRequestTaskActionTypes();

        assertEquals(List.of(
                RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_SUBMIT_APPLICATION,
                RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_SAVE_APPLICATION,
                RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_CANCEL_APPLICATION), allowedActions);
    }

    @Test
    void organisationAccountUpdateReview_allowsSubmitDecision() {
        List<RequestTaskActionType> allowedActions =
                RequestTaskType.ORGANISATION_ACCOUNT_UPDATE_REVIEW.getAllowedRequestTaskActionTypes();

        assertEquals(List.of(RequestTaskActionType.ORGANISATION_ACCOUNT_UPDATE_REVIEW_SUBMIT_DECISION), allowedActions);
    }
}