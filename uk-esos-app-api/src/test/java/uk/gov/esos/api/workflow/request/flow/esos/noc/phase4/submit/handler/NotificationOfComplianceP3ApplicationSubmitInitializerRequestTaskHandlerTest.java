package uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.submit.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.reporting.noc.phase3.domain.ContactPerson;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.dto.AccountOriginatedData;
import uk.gov.esos.api.workflow.request.core.domain.dto.OrganisationDetails;
import uk.gov.esos.api.workflow.request.core.domain.dto.OrganisationParticipantDetails;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.core.service.OrganisationAccountDetailsQueryService;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.submit.domain.NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload;

@ExtendWith(MockitoExtension.class)
class NotificationOfComplianceP4ApplicationSubmitInitializerRequestTaskHandlerTest {

    @InjectMocks
    private NotificationOfComplianceP4ApplicationSubmitInitializerRequestTaskHandler handler;

    @Mock
    private OrganisationAccountDetailsQueryService organisationAccountDetailsQueryService;

    @Test
    void initializePayload() {
        final long accountId = 1L;

        final Request request = Request.builder()
                .accountId(accountId)
                .build();

        final OrganisationDetails organisationDetails = OrganisationDetails.builder()
                .name("Name")
                .registrationNumber("R8282")
                .build();

        final OrganisationParticipantDetails participantDetails =
                OrganisationParticipantDetails.builder()
                        .firstName("FirstName")
                        .lastName("LastName")
                        .build();

        final AccountOriginatedData accountOriginatedData =
                AccountOriginatedData.builder()
                        .organisationDetails(organisationDetails)
                        .primaryContact(ContactPerson.builder()
                                .firstName("FirstName")
                                .lastName("LastName")
                                .build())
                        .build();

        final NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload expected =
                NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload.builder()
                        .payloadType(
                                RequestTaskPayloadType.NOTIFICATION_OF_COMPLIANCE_P4_APPLICATION_SUBMIT_PAYLOAD)
                        .accountOriginatedData(accountOriginatedData)
                        .build();

        when(organisationAccountDetailsQueryService.getOrganisationDetails(accountId))
                .thenReturn(organisationDetails);
        when(organisationAccountDetailsQueryService
                .getOrganisationPrimaryContactParticipantDetails(accountId))
                .thenReturn(participantDetails);
        when(organisationAccountDetailsQueryService
                .getOrganisationSecondaryContactParticipantDetails(accountId))
                .thenReturn(Optional.empty());

        // Invoke
        RequestTaskPayload actual = handler.initializePayload(request);

        // Verify
        assertThat(actual)
                .isInstanceOf(
                        NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload.class)
                .isEqualTo(expected);

        verify(organisationAccountDetailsQueryService, times(1))
                .getOrganisationDetails(accountId);
        verify(organisationAccountDetailsQueryService, times(1))
                .getOrganisationPrimaryContactParticipantDetails(accountId);
        verify(organisationAccountDetailsQueryService, times(1))
                .getOrganisationSecondaryContactParticipantDetails(accountId);
    }

    @Test
    void initializePayload_withSecondaryContact() {
        final long accountId = 1L;

        final Request request = Request.builder()
                .accountId(accountId)
                .build();

        final OrganisationDetails organisationDetails = OrganisationDetails.builder()
                .name("Name")
                .registrationNumber("R8282")
                .build();

        final OrganisationParticipantDetails primaryContact =
                OrganisationParticipantDetails.builder()
                        .firstName("FirstName")
                        .lastName("LastName")
                        .build();

        final OrganisationParticipantDetails secondaryContact =
                OrganisationParticipantDetails.builder()
                        .firstName("SecondFirstName")
                        .lastName("SecondLastName")
                        .build();

        final AccountOriginatedData accountOriginatedData =
                AccountOriginatedData.builder()
                        .organisationDetails(organisationDetails)
                        .primaryContact(ContactPerson.builder()
                                .firstName("FirstName")
                                .lastName("LastName")
                                .build())
                        .secondaryContact(ContactPerson.builder()
                                .firstName("SecondFirstName")
                                .lastName("SecondLastName")
                                .build())
                        .build();

        final NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload expected =
                NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload.builder()
                        .payloadType(
                                RequestTaskPayloadType.NOTIFICATION_OF_COMPLIANCE_P4_APPLICATION_SUBMIT_PAYLOAD)
                        .accountOriginatedData(accountOriginatedData)
                        .build();

        when(organisationAccountDetailsQueryService.getOrganisationDetails(accountId))
                .thenReturn(organisationDetails);
        when(organisationAccountDetailsQueryService
                .getOrganisationPrimaryContactParticipantDetails(accountId))
                .thenReturn(primaryContact);
        when(organisationAccountDetailsQueryService
                .getOrganisationSecondaryContactParticipantDetails(accountId))
                .thenReturn(Optional.of(secondaryContact));

        // Invoke
        RequestTaskPayload actual = handler.initializePayload(request);

        // Verify
        assertThat(actual)
                .isInstanceOf(
                        NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload.class)
                .isEqualTo(expected);
        verify(organisationAccountDetailsQueryService, times(1))
                .getOrganisationDetails(accountId);
        verify(organisationAccountDetailsQueryService, times(1))
                .getOrganisationPrimaryContactParticipantDetails(accountId);
        verify(organisationAccountDetailsQueryService, times(1))
                .getOrganisationSecondaryContactParticipantDetails(accountId);
    }

    @Test
    void getRequestTaskTypes() {
        assertThat(handler.getRequestTaskTypes())
                .containsExactly(
                        RequestTaskType.NOTIFICATION_OF_COMPLIANCE_P4_APPLICATION_SUBMIT);
    }
}