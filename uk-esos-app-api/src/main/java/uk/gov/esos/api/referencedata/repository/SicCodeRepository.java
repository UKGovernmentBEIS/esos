package uk.gov.esos.api.referencedata.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uk.gov.esos.api.referencedata.domain.SicCode;

import java.util.Collection;
import java.util.Set;

/**
 * Repository for {@link SicCode} objects.
 */
@Repository
public interface SicCodeRepository extends JpaRepository<SicCode, String> {

    @Query("select s.code from SicCode s where s.code in :codes")
    Set<String> findExistingCodes(@Param("codes") Collection<String> codes);
}
