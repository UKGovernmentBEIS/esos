package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestActionPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.domain.OrganisationAccountUpdateDecisionSubmittedRequestActionPayload;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateDecisionSubmittedAddRequestActionServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateDecisionSubmittedAddRequestActionService service;

    @Mock
    private RequestService requestService;

    @ParameterizedTest
    @CsvSource({
            "APPROVED, ORGANISATION_ACCOUNT_UPDATE_APPROVED",
            "REJECTED, ORGANISATION_ACCOUNT_UPDATE_REJECTED"
    })
    void addRequestAction(Decision decision, RequestActionType expectedActionType) {
        final String requestId = "ACU00015-1";
        final String regulatorAssignee = "regulatorAssignee";
        final OrganisationAccountPayload originalDetails = OrganisationAccountPayload.builder().registrationNumber("12345678").build();
        final OrganisationAccountPayload updatedDetails = OrganisationAccountPayload.builder().registrationNumber("87654321").build();
        final OrganisationAccountUpdateDecisionPayload decisionPayload = OrganisationAccountUpdateDecisionPayload.builder()
                .decision(decision)
                .reason("reason")
                .build();
        final Request request = Request.builder()
                .id(requestId)
                .accountId(15L)
                .payload(OrganisationAccountUpdateRequestPayload.builder()
                        .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                        .operatorAssignee("operatorAssignee")
                        .regulatorAssignee(regulatorAssignee)
                        .originalDetails(originalDetails)
                        .updatedDetails(updatedDetails)
                        .decision(decisionPayload)
                        .build())
                .build();

        when(requestService.findRequestById(requestId)).thenReturn(request);

        service.addRequestAction(requestId);

        final ArgumentCaptor<RequestActionPayload> payloadCaptor = ArgumentCaptor.forClass(RequestActionPayload.class);
        verify(requestService, times(1)).addActionToRequest(
                eq(request),
                payloadCaptor.capture(),
                eq(expectedActionType),
                eq(regulatorAssignee));

        assertThat(payloadCaptor.getValue()).isEqualTo(OrganisationAccountUpdateDecisionSubmittedRequestActionPayload.builder()
                .payloadType(RequestActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_DECISION_SUBMITTED_PAYLOAD)
                .decision(decisionPayload)
                .updatedDetails(updatedDetails)
                .build());
    }
}
