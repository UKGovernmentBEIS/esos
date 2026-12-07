package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountUpdateService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateApplyAccountDetailsServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateApplyAccountDetailsService service;

    @Mock
    private RequestService requestService;

    @Mock
    private OrganisationAccountUpdateService organisationAccountUpdateService;

    @Test
    void applyAccountDetails() {
        final String requestId = "ACU00015-1";
        final Long accountId = 15L;
        final OrganisationAccountPayload originalDetails = OrganisationAccountPayload.builder().name("Old org name").build();
        final OrganisationAccountPayload updatedDetails = OrganisationAccountPayload.builder().name("New org name").build();
        final Request request = Request.builder()
                .id(requestId)
                .accountId(accountId)
                .payload(OrganisationAccountUpdateRequestPayload.builder()
                        .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                        .originalDetails(originalDetails)
                        .updatedDetails(updatedDetails)
                        .build())
                .build();

        when(requestService.findRequestById(requestId)).thenReturn(request);

        service.applyAccountDetails(requestId);

        verify(requestService, times(1)).findRequestById(requestId);
        verify(organisationAccountUpdateService, times(1)).updateOrganisationAccountDetails(accountId, updatedDetails);
    }
}
