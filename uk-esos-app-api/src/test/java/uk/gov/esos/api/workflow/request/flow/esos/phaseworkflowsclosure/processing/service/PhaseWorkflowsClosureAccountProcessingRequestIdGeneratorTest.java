package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestSequenceRepository;


@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureAccountProcessingRequestIdGeneratorTest {

    @Mock
    private RequestSequenceRepository repository;

    @InjectMocks
    private PhaseWorkflowsClosureAccountProcessingRequestIdGenerator generator;

    @Test
    void getTypes() {
        List<RequestType> result = generator.getTypes();

        assertThat(result).containsExactly(RequestType.PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING);
    }

    @Test
    void getPrefix() {
        String result = generator.getPrefix();

        assertThat(result).isEqualTo("AWE");
    }
}
