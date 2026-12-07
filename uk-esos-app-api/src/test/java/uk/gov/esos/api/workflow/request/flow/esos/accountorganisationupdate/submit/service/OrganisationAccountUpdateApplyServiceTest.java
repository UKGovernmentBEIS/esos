package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.workflow.request.core.domain.RequestTask;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskActionPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateApplicationRequestTaskPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.submit.domain.OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateApplyServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateApplyService service;

    @Test
    void applySaveAction() {
        final OrganisationAccountPayload savedDetails = OrganisationAccountPayload.builder()
                .registrationNumber("12345678")
                .name("New org name")
                .build();
        final OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload taskActionPayload =
                OrganisationAccountUpdateSaveApplicationRequestTaskActionPayload.builder()
                        .payloadType(RequestTaskActionPayloadType.ORGANISATION_ACCOUNT_UPDATE_SAVE_APPLICATION_PAYLOAD)
                        .updatedDetails(savedDetails)
                        .build();
        final RequestTask requestTask = RequestTask.builder()
                .type(RequestTaskType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION)
                .payload(OrganisationAccountUpdateApplicationRequestTaskPayload.builder()
                        .payloadType(RequestTaskPayloadType.ORGANISATION_ACCOUNT_UPDATE_APPLICATION_PAYLOAD)
                        .updatedDetails(OrganisationAccountPayload.builder().name("Old org name").build())
                        .build())
                .build();

        service.applySaveAction(taskActionPayload, requestTask);

        assertThat(requestTask.getPayload()).isInstanceOf(OrganisationAccountUpdateApplicationRequestTaskPayload.class);
        assertThat(((OrganisationAccountUpdateApplicationRequestTaskPayload) requestTask.getPayload()).getUpdatedDetails())
                .isEqualTo(savedDetails);
    }
}
