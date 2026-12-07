package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service;

import org.springframework.stereotype.Service;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestSequenceRepository;
import uk.gov.esos.api.workflow.request.flow.common.service.AccountRequestSequenceRequestIdGenerator;

import java.util.List;

@Service
public class OrganisationAccountUpdateRequestIdGenerator extends AccountRequestSequenceRequestIdGenerator {

    public OrganisationAccountUpdateRequestIdGenerator(RequestSequenceRepository repository) {
        super(repository);
    }

    @Override
    public List<RequestType> getTypes() {
        return List.of(RequestType.ORGANISATION_ACCOUNT_UPDATE);
    }

    /**
     * Organisation account update prefix
     * @return ACU
     */
    @Override
    public String getPrefix() {
        return "ACU";
    }
}
