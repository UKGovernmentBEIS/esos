package uk.gov.esos.api.referencedata.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.testcontainers.junit.jupiter.Testcontainers;
import uk.gov.esos.api.AbstractContainerBaseTest;
import uk.gov.esos.api.referencedata.domain.SicCode;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers
@DataJpaTest
@Import(ObjectMapper.class)
class SicCodeRepositoryIT extends AbstractContainerBaseTest {

    @Autowired
    private SicCodeRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findExistingCodes() {
        entityManager.persist(SicCode.builder().code("01110").name("Growing of cereals").build());
        entityManager.persist(SicCode.builder().code("71111").name("Architectural activities").build());
        flushAndClear();

        final Set<String> actual = repository.findExistingCodes(List.of("01110", "71111", "12345", "abc"));

        assertThat(actual).containsExactlyInAnyOrder("01110", "71111");
    }

    @Test
    void findExistingCodes_none_found() {
        entityManager.persist(SicCode.builder().code("01110").name("Growing of cereals").build());
        flushAndClear();

        final Set<String> actual = repository.findExistingCodes(List.of("12345"));

        assertThat(actual).isEmpty();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
