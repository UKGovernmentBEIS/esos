package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestActionPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateApplicationSubmittedRequestActionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateAddSubmittedRequestActionServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateAddSubmittedRequestActionService service;

    @Mock
    private RequestService requestService;

    @Test
    void addRequestAction() {
        final String submitterId = "submitterId";
        final OrganisationAccountPayload originalDetails = OrganisationAccountPayload.builder().name("Old org name").build();
        final OrganisationAccountPayload updatedDetails = OrganisationAccountPayload.builder().name("New org name").build();
        final Request request = Request.builder()
                .id("ACU00015-1")
                .accountId(15L)
                .payload(OrganisationAccountUpdateRequestPayload.builder()
                        .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                        .operatorAssignee("operatorAssignee")
                        .originalDetails(originalDetails)
                        .updatedDetails(updatedDetails)
                        .build())
                .build();

        service.addRequestAction(request, submitterId);

        final ArgumentCaptor<RequestActionPayload> payloadCaptor = ArgumentCaptor.forClass(RequestActionPayload.class);
        verify(requestService, times(1)).addActionToRequest(
                eq(request),
                payloadCaptor.capture(),
                eq(RequestActionType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_SUBMITTED),
                eq(submitterId));
        verifyNoMoreInteractions(requestService);

        assertThat(payloadCaptor.getValue()).isEqualTo(OrganisationAccountUpdateApplicationSubmittedRequestActionPayload.builder()
                .payloadType(RequestActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_SUBMITTED_PAYLOAD)
                .updatedDetails(updatedDetails)
                .build());
    }
}
