package uk.gov.esos.api.workflow.request.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RequestRepository extends JpaRepository<Request, String> {

    @Override
    Optional<Request> findById(String id);

    @Transactional(readOnly = true)
    List<Request> findByAccountIdAndStatus(Long accountId, RequestStatus status);

    @Transactional(readOnly = true)
    List<Request> findByIdInAndStatus(Set<String> requestIds, RequestStatus status);
    
    @Transactional(readOnly = true)
    List<Request> findAllByAccountId(Long accountId);

    @Transactional(readOnly = true)
    List<Request> findAllByAccountIdIn(Set<Long> accountIds);
    
    @Transactional(readOnly = true)
    boolean existsByTypeAndStatusAndCompetentAuthority(RequestType type, RequestStatus status, CompetentAuthorityEnum competentAuthority);

    @Transactional(readOnly = true)
    boolean existsByAccountIdAndType(Long accountId, RequestType type);

    @Transactional(readOnly = true)
    boolean existsByAccountIdAndTypeAndStatus(Long accountId, RequestType type, RequestStatus status);
    
    @Transactional(readOnly = true)
    boolean existsByAccountIdAndTypeAndStatusIn(Long accountId, RequestType type, Set<RequestStatus> statuses);

    @Transactional(readOnly = true)
    Optional<Request> findByAccountIdAndType(Long accountId, RequestType type);
    
    @Transactional(readOnly = true)
    List<Request> findByTypeInAndStatus(Set<RequestType> types, RequestStatus status);

    @Transactional(readOnly = true)
    long countByAccountIdAndTypeAndCreationDateGreaterThanEqualAndCreationDateLessThan(Long accountId, RequestType type,
            LocalDateTime from, LocalDateTime to);

    @Transactional(readOnly = true)
    @Query("select req "
            + "from Request req "
            + "where req.type in :types "
            + "and req.status in :statuses "
            + "and exists (select qs.id "
            + "from QualificationStatus qs "
            + "where qs.account.id = req.accountId "
            + "and qs.phase = :phase "
            + "and qs.qualified = false) "
            + "order by req.accountId, req.id")
    List<Request> findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase(Set<RequestType> types,
            Set<RequestStatus> statuses, Phase phase);

}
