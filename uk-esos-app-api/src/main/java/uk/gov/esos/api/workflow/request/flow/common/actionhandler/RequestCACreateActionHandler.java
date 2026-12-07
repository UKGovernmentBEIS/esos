package uk.gov.esos.api.workflow.request.flow.common.actionhandler;

import org.springframework.transaction.annotation.Transactional;

import uk.gov.esos.api.authorization.core.domain.AppUser;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.core.domain.RequestCreateActionPayload;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestCreateActionType;

// TODO: Create a dedicated mapper if we ever need to start CA requests manually
public interface RequestCACreateActionHandler <T extends RequestCreateActionPayload> {

	@Transactional
    String process(CompetentAuthorityEnum ca, RequestCreateActionType type, T payload, AppUser appUser);

    RequestCreateActionType getType();
}
