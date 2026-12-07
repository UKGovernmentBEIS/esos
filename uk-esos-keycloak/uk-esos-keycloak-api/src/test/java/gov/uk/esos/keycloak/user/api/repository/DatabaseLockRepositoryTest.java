package gov.uk.esos.keycloak.user.api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import gov.uk.esos.keycloak.user.api.AbstractContainerBaseTest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DatabaseLockRepositoryTest extends AbstractContainerBaseTest {

    private static EntityManagerFactory entityManagerFactory;
    private static EntityManager entityManager;
    private DatabaseLockRepository repository;

    @BeforeAll
    public static void init() {
        entityManagerFactory = Persistence.createEntityManagerFactory("uk-esos");
    }

    @BeforeEach
    public void setup() {
        entityManager = entityManagerFactory.createEntityManager();
        repository = new DatabaseLockRepository(entityManager);

        // Same shape and rows as Keycloak 26.8: the Liquibase lock row (1) and the boot lock row (1000)
        entityManager.getTransaction().begin();
        entityManager.createNativeQuery("create table if not exists public.databasechangeloglock "
            + "(id integer primary key, locked boolean not null, lockgranted timestamp, lockedby varchar(255))")
            .executeUpdate();
        entityManager.createNativeQuery("delete from public.databasechangeloglock").executeUpdate();
        entityManager.createNativeQuery("insert into public.databasechangeloglock (id, locked) "
            + "values (1, false), (1000, false)").executeUpdate();
        entityManager.getTransaction().commit();
    }

    @AfterEach
    public void close() {
        entityManager.clear();
        entityManager.close();
    }

    @Test
    void lockAndUnlock_withMultipleKeycloakLockRows() {
        entityManager.getTransaction().begin();
        repository.obtainLock();
        assertThat(repository.isDataBaseLockedForMigration()).isFalse();
        repository.writeLockForMigration();
        entityManager.getTransaction().commit();

        entityManager.getTransaction().begin();
        repository.obtainLock();
        assertThat(repository.isDataBaseLockedForMigration()).isTrue();
        repository.unlock();
        entityManager.getTransaction().commit();

        entityManager.getTransaction().begin();
        assertThat(repository.isDataBaseLockedForMigration()).isFalse();
        entityManager.getTransaction().commit();
    }
}
