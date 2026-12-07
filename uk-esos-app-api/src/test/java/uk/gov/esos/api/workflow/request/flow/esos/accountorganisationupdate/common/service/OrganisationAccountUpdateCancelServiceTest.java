package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateCancelServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateCancelService service;

    @Mock
    private RequestService requestService;

    @Test
    void addActionToRequest() {
        String requestId = "ACU00015-1";
        String operatorAssignee = "operatorUserId";
        Request request = Request.builder()
                .id(requestId)
                .type(RequestType.ORGANISATION_ACCOUNT_UPDATE)
                .accountId(15L)
                .payload(OrganisationAccountUpdateRequestPayload.builder()
                        .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                        .operatorAssignee(operatorAssignee)
                        .build())
                .build();

        when(requestService.findRequestById(requestId)).thenReturn(request);

        service.addRequestAction(requestId);

        verify(requestService, times(1)).addActionToRequest(
                request,
                null,
                RequestActionType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_CANCELLED,
                operatorAssignee);
    }

}
