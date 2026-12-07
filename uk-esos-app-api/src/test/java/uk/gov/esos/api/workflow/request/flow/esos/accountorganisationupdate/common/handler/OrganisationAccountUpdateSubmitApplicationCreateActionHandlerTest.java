package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.handler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountDTO;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.account.organisation.service.OrganisationAccountQueryService;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.common.domain.ClassificationCodes;
import uk.gov.esos.api.common.domain.ClassificationType;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.dto.CountyAddressDTO;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.StartProcessRequestService;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestPayloadType;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestCreateActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateSubmitApplicationCreateActionHandlerTest {

    @InjectMocks
    private OrganisationAccountUpdateSubmitApplicationCreateActionHandler handler;

    @Mock
    private StartProcessRequestService startProcessRequestService;

    @Mock
    private OrganisationAccountQueryService organisationAccountQueryService;

    @Test
    void process() {
        final String requestId = "ACU00015-1";
        final String userId = "userId";
        final AppUser appUser = AppUser.builder().userId(userId).build();
        final Long accountId = 15L;
        final RequestCreateActionEmptyPayload createPayload = RequestCreateActionEmptyPayload.builder().build();
        final RequestCreateActionType type = RequestCreateActionType.ORGANISATION_ACCOUNT_UPDATE;
        final OrganisationAccountDTO account = buildAccount(accountId);
        final OrganisationAccountPayload accountPayload = buildAccountPayload();

        final RequestParams requestParams = RequestParams.builder()
                .type(RequestType.ORGANISATION_ACCOUNT_UPDATE)
                .accountId(accountId)
                .requestPayload(OrganisationAccountUpdateRequestPayload.builder()
                        .payloadType(RequestPayloadType.ORGANISATION_ACCOUNT_UPDATE_REQUEST_PAYLOAD)
                        .operatorAssignee(userId)
                        .originalDetails(accountPayload)
                        .updatedDetails(accountPayload)
                        .build())
                .build();

        when(organisationAccountQueryService.getOrganisationAccountById(accountId)).thenReturn(account);
        when(startProcessRequestService.startProcess(requestParams))
                .thenReturn(Request.builder().id(requestId).build());

        String result = handler.process(accountId, type, createPayload, appUser);

        assertThat(result).isEqualTo(requestId);
        verify(startProcessRequestService, times(1)).startProcess(requestParams);
        verify(organisationAccountQueryService, times(1)).getOrganisationAccountById(accountId);
    }

    @Test
    void process_originalAndUpdatedDetailsAreSeparateInstances() {
        final AppUser appUser = AppUser.builder().userId("userId").build();
        final Long accountId = 15L;

        when(organisationAccountQueryService.getOrganisationAccountById(accountId)).thenReturn(buildAccount(accountId));
        when(startProcessRequestService.startProcess(any()))
                .thenReturn(Request.builder().id("ACU00015-1").build());

        handler.process(accountId, RequestCreateActionType.ORGANISATION_ACCOUNT_UPDATE,
                RequestCreateActionEmptyPayload.builder().build(), appUser);

        final ArgumentCaptor<RequestParams> captor = ArgumentCaptor.forClass(RequestParams.class);
        verify(startProcessRequestService).startProcess(captor.capture());

        final OrganisationAccountUpdateRequestPayload payload =
                (OrganisationAccountUpdateRequestPayload) captor.getValue().getRequestPayload();

        assertThat(payload.getOriginalDetails()).isEqualTo(buildAccountPayload());
        assertThat(payload.getUpdatedDetails()).isEqualTo(buildAccountPayload());
        assertThat(payload.getOriginalDetails()).isNotSameAs(payload.getUpdatedDetails());
        assertThat(captor.getValue().getRequestMetadata()).isNull();
    }

    @Test
    void getType() {
        assertThat(handler.getType()).isEqualTo(RequestCreateActionType.ORGANISATION_ACCOUNT_UPDATE);
    }

    private OrganisationAccountDTO buildAccount(Long accountId) {
        return OrganisationAccountDTO.builder()
                .id(accountId)
                .organisationId("ORG000015")
                .status(OrganisationAccountStatus.LIVE)
                .registrationNumber("12345678")
                .name("Org name")
                .competentAuthority(CompetentAuthorityEnum.WALES)
                .address(buildAddress())
                .codes(buildCodes())
                .qualificationStatuses(buildQualificationStatuses())
                .build();
    }

    private OrganisationAccountPayload buildAccountPayload() {
        return OrganisationAccountPayload.builder()
                .registrationNumber("12345678")
                .name("Org name")
                .competentAuthority(CompetentAuthorityEnum.WALES)
                .address(buildAddress())
                .codes(buildCodes())
                .qualificationStatuses(buildQualificationStatuses())
                .build();
    }

    private CountyAddressDTO buildAddress() {
        return CountyAddressDTO.builder()
                .line1("line1")
                .city("city")
                .county("county")
                .postcode("postcode")
                .build();
    }

    private ClassificationCodes buildCodes() {
        return ClassificationCodes.builder()
                .type(ClassificationType.SIC)
                .codes(List.of("1234"))
                .build();
    }

    private List<QualificationStatusDTO> buildQualificationStatuses() {
        return List.of(
                QualificationStatusDTO.builder().phase(Phase.PHASE_3).qualified(true).build(),
                QualificationStatusDTO.builder().phase(Phase.PHASE_4).qualified(true).build());
    }
}
