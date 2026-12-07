package uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.submit.handler;

import java.util.Optional;
import java.util.Set;

import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.reporting.noc.phase3.domain.ContactPerson;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.esos.api.workflow.request.core.domain.dto.AccountOriginatedData;
import uk.gov.esos.api.workflow.request.core.domain.dto.OrganisationDetails;
import uk.gov.esos.api.workflow.request.core.domain.dto.OrganisationParticipantDetails;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestTaskType;
import uk.gov.esos.api.workflow.request.core.service.InitializeRequestTaskHandler;
import uk.gov.esos.api.workflow.request.core.service.OrganisationAccountDetailsQueryService;
import uk.gov.esos.api.workflow.request.flow.esos.noc.common.transform.ContactDetailsMapper;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.submit.domain.NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload;

@Service
@RequiredArgsConstructor
public class NotificationOfComplianceP4ApplicationSubmitInitializerRequestTaskHandler implements InitializeRequestTaskHandler {
	
	private final OrganisationAccountDetailsQueryService organisationAccountDetailsQueryService;
    private static final ContactDetailsMapper MAPPER = Mappers.getMapper(ContactDetailsMapper.class);

    @Override
    public RequestTaskPayload initializePayload(Request request) {

        // TODO add condition for NOC re-initialization, same as P3
        return initializeTaskPayload(request.getAccountId());
    }

    @Override
    public Set<RequestTaskType> getRequestTaskTypes() {
        return Set.of(RequestTaskType.NOTIFICATION_OF_COMPLIANCE_P4_APPLICATION_SUBMIT);
    }

    private NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload initializeTaskPayload(Long accountId) {
        OrganisationDetails organisationDetails = organisationAccountDetailsQueryService
                .getOrganisationDetails(accountId);

        OrganisationParticipantDetails primaryContact = organisationAccountDetailsQueryService
                .getOrganisationPrimaryContactParticipantDetails(accountId);
        Optional<ContactPerson> secondaryContact = organisationAccountDetailsQueryService
                .getOrganisationSecondaryContactParticipantDetails(accountId)
                .map(MAPPER::toContactPerson);

        return NotificationOfComplianceP4ApplicationSubmitRequestTaskPayload.builder()
                .payloadType(RequestTaskPayloadType.NOTIFICATION_OF_COMPLIANCE_P4_APPLICATION_SUBMIT_PAYLOAD)
                .accountOriginatedData(AccountOriginatedData.builder()
                        .organisationDetails(organisationDetails)
                        .primaryContact(MAPPER.toContactPerson(primaryContact))
                        .secondaryContact(secondaryContact.orElse(null))
                        .build())
                .build();
    }
}
