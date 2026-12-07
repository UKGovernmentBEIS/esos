package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.handler;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;
import uk.gov.esos.api.workflow.request.flow.common.actionhandler.RequestCACreateActionHandler;
import uk.gov.esos.api.workflow.request.flow.common.domain.RequestCreateActionEmptyPayload;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.service.PhaseWorkflowsClosureInitiateService;

@Component
@RequiredArgsConstructor
public class PhaseWorkflowsClosureCreateActionHandler implements RequestCACreateActionHandler<RequestCreateActionEmptyPayload> {

	private final PhaseWorkflowsClosureInitiateService phaseWorkflowsClosureInitiateService;

    @Override
	public String process(CompetentAuthorityEnum ca, RequestCreateActionType type, RequestCreateActionEmptyPayload payload, AppUser appUser) {
    	phaseWorkflowsClosureInitiateService.createPhaseWorkflowsClosure();
        return "";
	}


	@Override
	public RequestCreateActionType getType() {
		return RequestCreateActionType.PHASE_WORKFLOWS_CLOSURE;
	}
}
