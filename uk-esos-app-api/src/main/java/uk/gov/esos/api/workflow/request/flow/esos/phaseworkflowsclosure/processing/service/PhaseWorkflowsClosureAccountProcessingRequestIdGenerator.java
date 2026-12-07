package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service;

import java.util.List;

import org.springframework.stereotype.Service;

import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestSequenceRepository;
import uk.gov.esos.api.workflow.request.flow.common.service.AccountRequestSequenceRequestIdGenerator;

@Service
public class PhaseWorkflowsClosureAccountProcessingRequestIdGenerator extends AccountRequestSequenceRequestIdGenerator {

	public PhaseWorkflowsClosureAccountProcessingRequestIdGenerator(RequestSequenceRepository repository) {
        super(repository);
    }

    @Override
    public List<RequestType> getTypes() {
        return List.of(RequestType.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING);
    }

    @Override
    public String getPrefix() {
        return "AWE";
    }
}
