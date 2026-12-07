package uk.gov.esos.api.workflow.request.core.repository;

import jakarta.persistence.EntityManager;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.DirtiesContext;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.shaded.org.bouncycastle.cert.ocsp.Req;
import uk.gov.esos.api.AbstractContainerBaseTest;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.common.domain.CountyAddress;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.enumeration.AccountType;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.WorkflowEngineType;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.RequestMetadata;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers
@DataJpaTest
class RequestRepositoryIT extends AbstractContainerBaseTest {

    @Autowired
    private RequestRepository requestRepository;
    
    @Autowired
	private EntityManager entityManager;
    
    @Test
    void findByAccountIdAndStatus() {
        Long accountId = 1L;
        Request request = createRequest(accountId, CompetentAuthorityEnum.ENGLAND, RequestType.ORGANISATION_ACCOUNT_OPENING, RequestStatus.IN_PROGRESS, null);
        createRequest(accountId, CompetentAuthorityEnum.ENGLAND, RequestType.ORGANISATION_ACCOUNT_OPENING, RequestStatus.CANCELLED, null);

        flushAndClear();
        
        List<Request> result = requestRepository.findByAccountIdAndStatus(accountId, RequestStatus.IN_PROGRESS);
        
        assertThat(result).containsExactlyInAnyOrder(request);
    }

    @Test
    void findAllByAccountId() {
        Long accountId1 = 1L;
        Long accountId2 = 2L;

        Request acc1Request = createRequest(accountId1, CompetentAuthorityEnum.ENGLAND, RequestType.ORGANISATION_ACCOUNT_OPENING, RequestStatus.IN_PROGRESS, null);
        createRequest(accountId2, CompetentAuthorityEnum.ENGLAND, RequestType.ORGANISATION_ACCOUNT_OPENING, RequestStatus.IN_PROGRESS, null);

        flushAndClear();

        List<Request> retrievedRequests = requestRepository.findAllByAccountId(accountId1);

        assertThat(retrievedRequests).hasSize(1);
        assertThat(retrievedRequests)
            .extracting(Request::getId)
            .containsExactly(acc1Request.getId());
    }

    @Test
    void findAllByAccountIdInAndStatusIn() {
        Long accountId1 = 1L;
        Long accountId2 = 2L;
        Long accountId3 = 3L;

        Request acc1Request = createRequest(accountId1, CompetentAuthorityEnum.ENGLAND, RequestType.ORGANISATION_ACCOUNT_OPENING, RequestStatus.APPROVED, LocalDateTime.now());
        Request acc2Request = createRequest(accountId2, CompetentAuthorityEnum.ENGLAND, RequestType.ORGANISATION_ACCOUNT_OPENING, RequestStatus.IN_PROGRESS, null);
        createRequest(accountId3, CompetentAuthorityEnum.ENGLAND, RequestType.ORGANISATION_ACCOUNT_OPENING, RequestStatus.IN_PROGRESS, null);

        flushAndClear();

        List<Request> retrievedRequests = requestRepository.findAllByAccountIdIn(Set.of(accountId1, accountId2));

        assertThat(retrievedRequests).hasSize(2);
        assertThat(retrievedRequests)
            .extracting(Request::getId)
            .containsExactlyInAnyOrder(acc1Request.getId(), acc2Request.getId());
    }
    
    @Test
    void existsByTypeAndStatusAndCompetentAuthority_exists() {
    	RequestType type = RequestType.ORGANISATION_ACCOUNT_OPENING;
    	RequestStatus status= RequestStatus.IN_PROGRESS;
    	CompetentAuthorityEnum competentAuthority = CompetentAuthorityEnum.ENGLAND;
    	
    	createRequest(1L, competentAuthority, type, status, LocalDateTime.now());
    	
        flushAndClear();
        
        boolean result = requestRepository.existsByTypeAndStatusAndCompetentAuthority(type, status, competentAuthority);
        
        assertThat(result).isTrue();
    }
    
    @Test
    void existsByTypeAndStatusAndCompetentAuthority_not_exist() {
    	RequestType type = RequestType.ORGANISATION_ACCOUNT_OPENING;
    	RequestStatus status= RequestStatus.IN_PROGRESS;
    	CompetentAuthorityEnum competentAuthority = CompetentAuthorityEnum.ENGLAND;
    	
    	createRequest(1L, competentAuthority, type, RequestStatus.APPROVED, LocalDateTime.now());
        createRequest(2L, CompetentAuthorityEnum.OPRED, type, status, LocalDateTime.now());
        
        flushAndClear();
        
        boolean result = requestRepository.existsByTypeAndStatusAndCompetentAuthority(type, status, competentAuthority);
        
        assertThat(result).isFalse();
    }

    @Test
    void existsByAccountIdAndTypeAndStatus_exists() {
        RequestType type = RequestType.PROGRESS_UPDATE_1_P3;
        RequestStatus status= RequestStatus.COMPLETED;
        CompetentAuthorityEnum competentAuthority = CompetentAuthorityEnum.ENGLAND;

        createRequest(1L, competentAuthority, type, status, LocalDateTime.now());

        flushAndClear();

        boolean result = requestRepository.existsByAccountIdAndTypeAndStatus(1L,type, status);

        assertThat(result).isTrue();
    }

    @Test
    void existsByAccountIdAndTypeAndStatus_not_exists() {
        RequestType type = RequestType.ACTION_PLAN_P3;
        RequestStatus status= RequestStatus.IN_PROGRESS;
        CompetentAuthorityEnum competentAuthority = CompetentAuthorityEnum.ENGLAND;

        createRequest(2L, competentAuthority, type, status, LocalDateTime.now());

        boolean result = requestRepository.existsByAccountIdAndTypeAndStatus(1L,type, status);

        assertThat(result).isFalse();
    }

    @Test
    void findByAccountAndType() {
        RequestType type = RequestType.PROGRESS_UPDATE_1_P3;
        RequestStatus status= RequestStatus.COMPLETED;
        CompetentAuthorityEnum competentAuthority = CompetentAuthorityEnum.ENGLAND;

        Request request = createRequest(1L, competentAuthority, type, status, LocalDateTime.now());

        flushAndClear();

        Optional<Request> result = requestRepository.findByAccountIdAndType(1L,type);

        assertThat(result.isPresent()).isTrue();
        assertThat(result.get()).isEqualTo(request);
    }

    @Test
    void findByAccountAndType_not_found() {
        RequestType type = RequestType.PROGRESS_UPDATE_1_P3;
        RequestStatus status= RequestStatus.COMPLETED;
        CompetentAuthorityEnum competentAuthority = CompetentAuthorityEnum.ENGLAND;

        Request request = createRequest(2L, competentAuthority, type, status, LocalDateTime.now());

        flushAndClear();

        Optional<Request> result = requestRepository.findByAccountIdAndType(1L,type);

        assertThat(result.isPresent()).isFalse();
    }

    
    @Test
    void countByAccountIdAndTypeAndCreationDateGreaterThanEqualAndCreationDateLessThan() {
        Long accountId = 1L;
        LocalDateTime from = LocalDateTime.of(2026, 10, 19, 0, 0);
        LocalDateTime to = from.plusDays(1);

        createRequestCreatedAt(accountId, RequestType.ORGANISATION_ACCOUNT_UPDATE, RequestStatus.COMPLETED, from);
        createRequestCreatedAt(accountId, RequestType.ORGANISATION_ACCOUNT_UPDATE, RequestStatus.CANCELLED, to.minusNanos(1000));
        createRequestCreatedAt(accountId, RequestType.ORGANISATION_ACCOUNT_UPDATE, RequestStatus.IN_PROGRESS, to);
        createRequestCreatedAt(accountId, RequestType.ORGANISATION_ACCOUNT_UPDATE, RequestStatus.COMPLETED, from.minusSeconds(1));
        createRequestCreatedAt(accountId, RequestType.ACCOUNT_CLOSURE, RequestStatus.IN_PROGRESS, from.plusHours(1));
        createRequestCreatedAt(2L, RequestType.ORGANISATION_ACCOUNT_UPDATE, RequestStatus.COMPLETED, from.plusHours(1));

        flushAndClear();

        long result = requestRepository.countByAccountIdAndTypeAndCreationDateGreaterThanEqualAndCreationDateLessThan(
                accountId, RequestType.ORGANISATION_ACCOUNT_UPDATE, from, to);

        assertThat(result).isEqualTo(2);
    }

    @Test
    void findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase() {
        createOrganisationAccount(1L, false);
        createOrganisationAccount(2L, false);
        createOrganisationAccount(3L, true);
        createOrganisationAccount(4L, null);

        createRequest("PU1000001-P3", 1L, RequestType.PROGRESS_UPDATE_1_P3, RequestStatus.IN_PROGRESS);
        createRequest("AP000001-P3", 1L, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED);
        createRequest("PU2000001-P3", 1L, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.CANCELLED);
        createRequest("NOC000001-P3", 1L, RequestType.NOTIFICATION_OF_COMPLIANCE_P3, RequestStatus.COMPLETED);
        createRequest("AP000001-P4", 1L, RequestType.ACTION_PLAN_P4, RequestStatus.IN_PROGRESS);
        createRequest("PU2000002-P3", 2L, RequestType.PROGRESS_UPDATE_2_P3, RequestStatus.COMPLETED);
        createRequest("AP000002-P3", 2L, RequestType.ACTION_PLAN_P3, RequestStatus.WITHDRAWN);
        createRequest("AP000003-P3", 3L, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED);
        createRequest("AP000004-P3", 4L, RequestType.ACTION_PLAN_P3, RequestStatus.IN_PROGRESS);
        createRequest("AP000005-P3", 5L, RequestType.ACTION_PLAN_P3, RequestStatus.COMPLETED);

        flushAndClear();

        List<Request> result = requestRepository.findAllByTypeInAndStatusInAndAccountNotQualifiedForPhase(
                Set.of(RequestType.ACTION_PLAN_P3, RequestType.PROGRESS_UPDATE_1_P3, RequestType.PROGRESS_UPDATE_2_P3),
                Set.of(RequestStatus.COMPLETED, RequestStatus.IN_PROGRESS),
                Phase.PHASE_3);

        assertThat(result)
            .extracting(Request::getId)
            .containsExactly("AP000001-P3", "PU1000001-P3", "PU2000002-P3");
    }

    private void createOrganisationAccount(Long id, Boolean phase3Qualified) {
        OrganisationAccount account = OrganisationAccount.builder()
            .id(id)
            .name("name" + id)
            .accountType(AccountType.ORGANISATION)
            .competentAuthority(CompetentAuthorityEnum.ENGLAND)
            .status(OrganisationAccountStatus.LIVE)
            .organisationId(String.format("ORG%06d", id))
            .address(CountyAddress.builder()
                .line1("line1")
                .city("city")
                .county("county")
                .postcode("code")
                .build())
            .location(CompetentAuthorityEnum.ENGLAND)
            .build();

        List<QualificationStatus> qualificationStatuses = new ArrayList<>(List.of(
                QualificationStatus.builder().account(account).phase(Phase.PHASE_4).qualified(false).build()));
        if (phase3Qualified != null) {
            qualificationStatuses.add(QualificationStatus.builder().account(account).phase(Phase.PHASE_3).qualified(phase3Qualified).build());
        }
        account.setQualificationStatuses(qualificationStatuses);

        entityManager.persist(account);
    }

    private void createRequest(String id, Long accountId, RequestType type, RequestStatus status) {
        entityManager.persist(Request.builder()
            .id(id)
            .engine(WorkflowEngineType.FLOWABLE)
            .accountId(accountId)
            .type(type)
            .status(status)
            .competentAuthority(CompetentAuthorityEnum.ENGLAND)
            .build());
    }

    private void createRequestCreatedAt(Long accountId, RequestType type, RequestStatus status, LocalDateTime creationDate) {
        Request request = createRequest(accountId, CompetentAuthorityEnum.ENGLAND, type, status, null);
        request.setCreationDate(creationDate);
    }

	private Request createRequest(Long accountId, CompetentAuthorityEnum competentAuthority, RequestType type,
			RequestStatus status, LocalDateTime endDate) {
		return createRequest(accountId, competentAuthority, type, status, endDate, null);
	}
    
	private Request createRequest(Long accountId, CompetentAuthorityEnum competentAuthority, RequestType type,
			RequestStatus status, LocalDateTime endDate, Long verificationBodyId) {
		return createRequest(accountId, competentAuthority, type, status, endDate, verificationBodyId, null);
	}
    
	private Request createRequest(Long accountId, CompetentAuthorityEnum competentAuthority, RequestType type,
			RequestStatus status, LocalDateTime endDate, Long verificationBodyId, RequestMetadata metadata) {
        Request request = 
                Request.builder()
                    .id(RandomStringUtils.random(5))
                    .engine(WorkflowEngineType.CAMUNDA)
                    .accountId(accountId)
                    .type(type)
                    .status(status)
                    .competentAuthority(competentAuthority)
                    .verificationBodyId(verificationBodyId)
                    .endDate(endDate)
                    .metadata(metadata)
                    .build();
        entityManager.persist(request);
        return request;
    }
    
    private void flushAndClear() {
		entityManager.flush();
		entityManager.clear();
	}

}
