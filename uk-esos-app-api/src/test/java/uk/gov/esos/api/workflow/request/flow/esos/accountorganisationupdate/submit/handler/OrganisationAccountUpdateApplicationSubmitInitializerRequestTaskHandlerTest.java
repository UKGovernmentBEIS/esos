package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.handler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateApplicationRequestTaskPayload;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateApplicationSubmitInitializerRequestTaskHandlerTest {

    @InjectMocks
    private OrganisationAccountUpdateApplicationSubmitInitializerRequestTaskHandler handler;

    @Test
    void initializePayload() {
        final OrganisationAccountPayload originalDetails = OrganisationAccountPayload.builder()
                .name("Original Org")
                .build();
        final OrganisationAccountPayload updatedDetails = OrganisationAccountPayload.builder()
                .name("Some Org")
                .build();

        final Request request = Request.builder()
                .accountId(15L)
                .payload(OrganisationAccountUpdateRequestPayload.builder()
                        .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                        .originalDetails(originalDetails)
                        .updatedDetails(updatedDetails)
                        .build())
                .build();

        final OrganisationAccountUpdateApplicationRequestTaskPayload expected =
                OrganisationAccountUpdateApplicationRequestTaskPayload.builder()
                        .payloadType(RequestTaskPayloadType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_PAYLOAD)
                        .originalDetails(originalDetails)
                        .updatedDetails(updatedDetails)
                        .build();

        RequestTaskPayload actual = handler.initializePayload(request);

        assertThat(actual)
                .isInstanceOf(OrganisationAccountUpdateApplicationRequestTaskPayload.class)
                .isEqualTo(expected);
    }

    @Test
    void getRequestTaskTypes() {
        assertThat(handler.getRequestTaskTypes()).containsExactly(RequestTaskType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION);
    }
}
