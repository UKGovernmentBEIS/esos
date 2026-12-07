package gov.uk.esos.keycloak.user.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import gov.uk.esos.keycloak.user.api.model.UserOtpValidationDTO;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.common.ClientConnection;
import org.keycloak.credential.CredentialProvider;
import org.keycloak.credential.OTPCredentialProvider;
import org.keycloak.models.KeycloakContext;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakUriInfo;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.credential.OTPCredentialModel;
import org.keycloak.services.managers.BruteForceProtector;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserOtpServiceTest {

    private static final String EMAIL = "user@email";
    private static final String OTP = "123456";

    @InjectMocks
    private UserOtpService userOtpService;

    @Mock
    private KeycloakSession session;

    @Mock
    private UserSessionService userSessionService;

    @Mock
    private KeycloakContext context;

    @Mock
    private RealmModel realm;

    @Mock
    private UserModel user;

    @Mock
    private KeycloakUriInfo uriInfo;

    @Mock
    private ClientConnection connection;

    @Mock
    private OTPCredentialProvider credentialProvider;

    @Mock
    private OTPCredentialModel credential;

    @Mock
    private BruteForceProtector protector;

    @BeforeEach
    void setUp() {
        when(userSessionService.getUserByEmail(EMAIL)).thenReturn(user);
        when(session.getProvider(CredentialProvider.class, "keycloak-otp")).thenReturn(credentialProvider);
        when(session.getProvider(BruteForceProtector.class)).thenReturn(protector);
        when(session.getContext()).thenReturn(context);
        when(context.getRealm()).thenReturn(realm);
        when(context.getUri()).thenReturn(uriInfo);
        when(credentialProvider.getDefaultCredential(session, realm, user)).thenReturn(credential);
        when(credentialProvider.getType()).thenReturn(OTPCredentialModel.TYPE);
        when(credential.getId()).thenReturn("credential-id");
        when(realm.isBruteForceProtected()).thenReturn(true);
        when(protector.isTemporarilyDisabled(session, realm, user)).thenReturn(false);
        when(context.getConnection()).thenReturn(connection);
    }

    @Test
    void validateUserOtp_invalidOtp_recordsFailedOtpLogin() {
        when(credentialProvider.isValid(eq(realm), eq(user), any())).thenReturn(false);

        // Returned, not thrown: an exception would roll back the transaction holding the failure count
        assertThat(userOtpService.validateUserOtp(new UserOtpValidationDTO(OTP, EMAIL))).isFalse();

        verify(protector).failedLogin(realm, user, connection, uriInfo, Set.of("otp"));
        verify(protector, never()).successfulLogin(any(), any(), any(), any(), any());
    }

    @Test
    void validateUserOtp_validOtp_recordsSuccessfulOtpLogin() {
        when(credentialProvider.isValid(eq(realm), eq(user), any())).thenReturn(true);

        assertThat(userOtpService.validateUserOtp(new UserOtpValidationDTO(OTP, EMAIL))).isTrue();

        verify(protector).successfulLogin(realm, user, connection, uriInfo, Set.of("otp"));
        verify(protector, never()).failedLogin(any(), any(), any(), any(), any());
    }
}
