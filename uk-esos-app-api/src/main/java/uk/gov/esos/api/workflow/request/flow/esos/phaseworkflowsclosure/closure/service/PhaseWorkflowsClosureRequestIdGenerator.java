package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.service;

import java.util.List;

import org.springframework.stereotype.Service;

import uk.gov.esos.api.workflow.request.core.domain.RequestSequence;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestSequenceRepository;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;
import uk.gov.esos.api.workflow.request.flow.common.service.RequestSequenceRequestIdGenerator;

@Service
public class PhaseWorkflowsClosureRequestIdGenerator extends RequestSequenceRequestIdGenerator {

    private static final String REQUEST_ID_FORMATTER = "%s-%d";

    public PhaseWorkflowsClosureRequestIdGenerator(RequestSequenceRepository repository) {
        super(repository);
    }

    @Override
    protected RequestSequence resolveRequestSequence(RequestParams params) {
    	final RequestType type = params.getType();

        return repository.findByType(type).orElse(new RequestSequence(type));
    }

    @Override
    protected String generateRequestId(Long sequenceNo, RequestParams params) {
        return String.format(REQUEST_ID_FORMATTER, getPrefix(), sequenceNo);
    }

    @Override
    public List<RequestType> getTypes() {
        return List.of(RequestType.PHASE_WORKFLOWS_CLOSURE);
    }

    @Override
    public String getPrefix() {
        return "PWC";
    }
}
