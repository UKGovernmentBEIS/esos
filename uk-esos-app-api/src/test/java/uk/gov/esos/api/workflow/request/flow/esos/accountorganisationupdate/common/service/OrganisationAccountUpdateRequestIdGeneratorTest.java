package uk.gov.esos.api.workflow.request.flow.esos.accountorganisationupdate.common.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.workflow.request.core.domain.RequestSequence;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.core.repository.RequestSequenceRepository;
import uk.gov.esos.api.workflow.request.flow.common.domain.dto.RequestParams;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationAccountUpdateRequestIdGeneratorTest {

    @Mock
    private RequestSequenceRepository repository;

    @InjectMocks
    private OrganisationAccountUpdateRequestIdGenerator generator;

    @Test
    void generate_incrementsSequencePerAccount() {
        final RequestParams params = RequestParams.builder()
                .accountId(15L)
                .type(RequestType.ORGANISATION_ACCOUNT_UPDATE)
                .build();

        // simulates what would actually be stored in the DB after the first generate() call
        final RequestSequence persistedAfterFirstCall =
                new RequestSequence("15", RequestType.ORGANISATION_ACCOUNT_UPDATE);
        persistedAfterFirstCall.incrementSequenceAndGet();

        when(repository.findByBusinessIdentifierAndType("15", RequestType.ORGANISATION_ACCOUNT_UPDATE))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(persistedAfterFirstCall));

        final String firstRequestId = generator.generate(params);
        final String secondRequestId = generator.generate(params);

        assertThat(firstRequestId).isEqualTo("ACU00015-1");
        assertThat(secondRequestId).isEqualTo("ACU00015-2");
        verify(repository, times(2)).save(any(RequestSequence.class));
    }

    @Test
    void getPrefix() {
        assertThat(generator.getPrefix()).isEqualTo("ACU");
    }

    @Test
    void getTypes() {
        assertThat(generator.getTypes()).containsExactly(RequestType.ORGANISATION_ACCOUNT_UPDATE);
    }
}
