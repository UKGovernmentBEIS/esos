package uk.gov.esos.api.workflow.request.core.domain.enumeration;

import org.junit.jupiter.api.Test;
import uk.gov.esos.api.common.domain.enumeration.AccountType;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RequestTypeTest {

    @Test
    void getAvailableForStartNewTaskRequestTypes_excludesOrganisationAccountUpdate() {
        Set<RequestType> availableRequestTypes =
                RequestType.getAvailableForStartNewTaskRequestTypes(AccountType.ORGANISATION);

        assertThat(availableRequestTypes).doesNotContain(RequestType.ORGANISATION_ACCOUNT_UPDATE);
        assertThat(availableRequestTypes).containsExactlyInAnyOrder(
                RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                RequestType.ACTION_PLAN_P3,
                RequestType.PROGRESS_UPDATE_1_P3,
                RequestType.PROGRESS_UPDATE_2_P3,
                RequestType.NOTIFICATION_OF_COMPLIANCE_P4,
                RequestType.ACTION_PLAN_P4,
                RequestType.PROGRESS_UPDATE_1_P4,
                RequestType.PROGRESS_UPDATE_2_P4,
                RequestType.ACCOUNT_CLOSURE
        );
    }

    @Test
    void getAvailableForAccountCreateRequestTypes_includesOrganisationAccountUpdate() {
        Set<RequestType> availableRequestTypes =
                RequestType.getAvailableForAccountCreateRequestTypes(AccountType.ORGANISATION);

        assertThat(availableRequestTypes).containsExactlyInAnyOrder(
                RequestType.NOTIFICATION_OF_COMPLIANCE_P3,
                RequestType.ACTION_PLAN_P3,
                RequestType.PROGRESS_UPDATE_1_P3,
                RequestType.PROGRESS_UPDATE_2_P3,
                RequestType.NOTIFICATION_OF_COMPLIANCE_P4,
                RequestType.ACTION_PLAN_P4,
                RequestType.PROGRESS_UPDATE_1_P4,
                RequestType.PROGRESS_UPDATE_2_P4,
                RequestType.ACCOUNT_CLOSURE,
                RequestType.ORGANISATION_ACCOUNT_UPDATE
        );
    }
}
