package uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.common.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestMetadataType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestCreateActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.common.domain.NotificationOfComplianceP4RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.common.domain.NotificationOfComplianceP4RequestPayload;

@ExtendWith(MockitoExtension.class)
class NotificationOfComplianceP4SubmitApplicationCreateActionHandlerTest {

	@InjectMocks
    private NotificationOfComplianceP4SubmitApplicationCreateActionHandler handler;

    @Mock
    private StartProcessRequestService startProcessRequestService;

    @Test
    void process() {
        final String requestId = "NOC00001-P4";
        final String userId = "userId";
        final AppUser appUser = AppUser.builder().userId(userId).build();
        final Long accountId = 1L;
        final RequestCreateActionEmptyPayload createPayload = RequestCreateActionEmptyPayload.builder().build();
        final RequestCreateActionType type = RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P4;

        final RequestParams requestParams = RequestParams.builder()
                .type(RequestType.NOTIFICATION_OF_COMPLIANCE_P4)
                .accountId(accountId)
                .requestPayload(NotificationOfComplianceP4RequestPayload.builder()
                        .payloadType(RequestPayloadType.NOTIFICATION_OF_COMPLIANCE_P4_REQUEST_PAYLOAD)
                        .operatorAssignee(userId)
                        .build())
                .requestMetadata(NotificationOfComplianceP4RequestMetadata.builder()
                        .type(RequestMetadataType.NOTIFICATION_OF_COMPLIANCE_P4)
                        .phase(Phase.PHASE_4)
                        .build())
                .build();

        when(startProcessRequestService.startProcess(requestParams))
                .thenReturn(Request.builder().id(requestId).build());

        // Invoke
        String result = handler.process(accountId, type, createPayload, appUser);

        // Verify
        assertThat(result).isEqualTo(requestId);
        verify(startProcessRequestService, times(1)).startProcess(requestParams);
    }

    @Test
    void getType() {
        assertThat(handler.getType()).isEqualTo(RequestCreateActionType.NOTIFICATION_OF_COMPLIANCE_P4);
    }
}
