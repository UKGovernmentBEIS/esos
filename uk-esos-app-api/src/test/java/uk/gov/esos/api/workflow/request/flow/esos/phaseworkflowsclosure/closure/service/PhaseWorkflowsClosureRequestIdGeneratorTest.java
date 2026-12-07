package uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.closure.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.esos.api.workflow.request.core.domain.RequestSequence;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestSequenceRepository;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;

@ExtendWith(MockitoExtension.class)
class PhaseWorkflowsClosureRequestIdGeneratorTest {

    @Mock
    private RequestSequenceRepository repository;

    private TestablePhaseWorkflowsClosureRequestIdGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new TestablePhaseWorkflowsClosureRequestIdGenerator(repository);
    }

    @Test
    void getTypes() {
        List<RequestType> result = generator.getTypes();

        assertThat(result).containsExactly(RequestType.PHASE_WORKFLOWS_CLOSURE);
    }

    @Test
    void getPrefix() {
        String result = generator.getPrefix();

        assertThat(result).isEqualTo("PWC");
    }

    @Test
    void resolveRequestSequence_whenSequenceExists() {
        final RequestType type = RequestType.PHASE_WORKFLOWS_CLOSURE;
        final RequestParams params = RequestParams.builder()
                .type(type)
                .build();
        final RequestSequence sequence = new RequestSequence(type);

        when(repository.findByType(type)).thenReturn(Optional.of(sequence));

        // Invoke
        RequestSequence result = generator.resolve(params);

        // Verify
        assertThat(result).isSameAs(sequence);
        verify(repository).findByType(type);
    }

    @Test
    void resolveRequestSequence_whenSequenceDoesNotExist() {
        final RequestType type = RequestType.PHASE_WORKFLOWS_CLOSURE;
        final RequestParams params = RequestParams.builder()
                .type(type)
                .build();

        when(repository.findByType(type)).thenReturn(Optional.empty());

        // Invoke
        RequestSequence result = generator.resolve(params);

        // Verify
        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(type);
        verify(repository).findByType(type);
    }

    @Test
    void generateRequestId() {
        final Long sequenceNo = 123L;
        final RequestParams params = RequestParams.builder()
                .type(RequestType.PHASE_WORKFLOWS_CLOSURE)
                .build();

        // Invoke
        String result = generator.generate(sequenceNo, params);

        // Verify
        assertThat(result).isEqualTo("PWC-123");
    }

    private static class TestablePhaseWorkflowsClosureRequestIdGenerator
            extends PhaseWorkflowsClosureRequestIdGenerator {

        TestablePhaseWorkflowsClosureRequestIdGenerator(RequestSequenceRepository repository) {
            super(repository);
        }

        RequestSequence resolve(RequestParams params) {
            return resolveRequestSequence(params);
        }

        String generate(Long sequenceNo, RequestParams params) {
            return generateRequestId(sequenceNo, params);
        }
    }
}
