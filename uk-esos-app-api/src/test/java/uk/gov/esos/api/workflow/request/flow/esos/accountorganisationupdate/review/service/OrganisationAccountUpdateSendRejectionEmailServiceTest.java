package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.review.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.account.organisation.domain.dto.OrganisationAccountPayload;
import uk.gov.esos.api.common.config.AppProperties;
import uk.gov.esos.api.notification.mail.config.property.NotificationProperties;
import uk.gov.esos.api.notification.mail.constants.EmailNotificationTemplateConstants;
import uk.gov.esos.api.notification.mail.domain.EmailData;
import uk.gov.esos.api.notification.mail.service.NotificationEmailService;
import uk.gov.esos.api.notification.template.domain.enumeration.NotificationTemplateName;
import uk.gov.esos.api.user.application.UserService;
import uk.gov.esos.api.user.core.domain.dto.ApplicationUserDTO;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.Decision;
import uk.gov.esos.api.workflow.request.core.service.RequestService;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateDecisionPayload;
import uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.domain.OrganisationAccountUpdateRequestPayload;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateSendRejectionEmailServiceTest {

    @InjectMocks
    private OrganisationAccountUpdateSendRejectionEmailService service;

    @Mock
    private RequestService requestService;

    @Mock
    private UserService userService;

    @Mock
    private NotificationEmailService notificationEmailService;

    @Mock
    private NotificationProperties notificationProperties;

    @Mock
    private AppProperties appProperties;

    @Test
    void sendEmail() {
        final String requestId = "ACU00015-1";
        final String operatorUserId = "operatorUserId";
        final String operatorUserEmail = "operator@esos.uk";
        final OrganisationAccountUpdateRequestPayload requestPayload = OrganisationAccountUpdateRequestPayload.builder()
                .operatorAssignee(operatorUserId)
                .regulatorAssignee("regulatorUserId")
                .originalDetails(OrganisationAccountPayload.builder().name("Original Org").build())
                .updatedDetails(OrganisationAccountPayload.builder().name("Updated Org").build())
                .decision(OrganisationAccountUpdateDecisionPayload.builder().decision(Decision.REJECTED).reason("decision reason").build())
                .build();

        when(requestService.findRequestById(requestId)).thenReturn(Request.builder().id(requestId).payload(requestPayload).build());
        when(userService.getUserById(operatorUserId)).thenReturn(ApplicationUserDTO.builder().email(operatorUserEmail).build());

        AppProperties.Web web = mock(AppProperties.Web.class);
        when(appProperties.getWeb()).thenReturn(web);
        when(web.getUrl()).thenReturn("url");

        NotificationProperties.Email notificationEmail = mock(NotificationProperties.Email.class);
        when(notificationProperties.getEmail()).thenReturn(notificationEmail);
        when(notificationEmail.getEsosHelpdesk()).thenReturn("esosHelpdesk");

        service.sendEmail(requestId);

        ArgumentCaptor<EmailData> emailDataCaptor = ArgumentCaptor.forClass(EmailData.class);
        verify(notificationEmailService, times(1)).notifyRecipient(emailDataCaptor.capture(), eq(operatorUserEmail));
        EmailData emailData = emailDataCaptor.getValue();
        assertThat(emailData.getNotificationTemplateData().getTemplateName()).isEqualTo(NotificationTemplateName.ORGANISATION_ACCOUNT_UPDATE_REJECTED);
        assertThat(emailData.getNotificationTemplateData().getTemplateParams())
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        EmailNotificationTemplateConstants.ACCOUNT_APPLICATION_REJECTED_REASON, "decision reason",
                        EmailNotificationTemplateConstants.HOME_URL, "url",
                        EmailNotificationTemplateConstants.ESOS_HELPDESK, "esosHelpdesk"));
    }
}
