package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestCreateActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service.PhaseWorkflowsClosureInitiateService;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureCreateActionHandlerTest {

    @InjectMocks
    private PhaseWorkflowsClosureCreateActionHandler handler;

    @Mock
    private PhaseWorkflowsClosureInitiateService phaseWorkflowsClosureInitiateService;

    @Test
    void process() {
        final CompetentAuthorityEnum ca = CompetentAuthorityEnum.ENGLAND;
        final RequestCreateActionType type = RequestCreateActionType.PHASE_WORKFLOWS_CLOSURE;
        final RequestCreateActionEmptyPayload payload = new RequestCreateActionEmptyPayload();
        final AppUser appUser = AppUser.builder().build();

        // Invoke
        String result = handler.process(ca, type, payload, appUser);

        // Verify
        assertThat(result).isEmpty();
        verify(phaseWorkflowsClosureInitiateService, times(1))
                .createPhaseWorkflowsClosure();
    }

    @Test
    void getType() {
        // Invoke
        RequestCreateActionType result = handler.getType();

        // Verify
        assertThat(result).isEqualTo(RequestCreateActionType.PHASE_WORKFLOWS_CLOSURE);
    }
}
