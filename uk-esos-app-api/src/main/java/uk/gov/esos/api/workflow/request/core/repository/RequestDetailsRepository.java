package uk.gov.esos.api.workflow.request.core.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQuery;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.workflow.request.core.domain.QRequest;
import uk.gov.esos.api.workflow.request.core.domain.dto.RequestDetailsDTO;
import uk.gov.esos.api.workflow.request.core.domain.dto.RequestDetailsSearchResults;
import uk.gov.esos.api.workflow.request.core.domain.dto.RequestSearchCriteria;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestHistoryCategory;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType;
import uk.gov.esos.api.workflow.request.flow.common.domain.ReportingRequestMetadata;

@Repository
public class RequestDetailsRepository {

    @PersistenceContext
    private EntityManager entityManager;
    
    public RequestDetailsSearchResults findRequestDetailsBySearchCriteria(RequestSearchCriteria criteria) {
        QRequest request = QRequest.request;

        JPAQuery<RequestDetailsDTO> query = new JPAQuery<>(entityManager);

		Set<RequestType> requestTypes = ObjectUtils.isEmpty(criteria.getRequestTypes())
				? RequestType.getRequestTypesByCategory(criteria.getCategory())
				: criteria.getRequestTypes().stream()
						.filter(type -> criteria.getCategory() == type.getCategory())
						.collect(Collectors.toSet());

        BooleanBuilder whereClause = new BooleanBuilder();
        
        if(criteria.getAccountId() != null) {
        	whereClause.and(request.accountId.eq(criteria.getAccountId()));
        }
        
        if(criteria.getCompetentAuthority() != null) {
        	whereClause.and(request.competentAuthority.eq(criteria.getCompetentAuthority()));
        }
        
        whereClause.and(request.type.in(requestTypes));
        
        if(!criteria.getRequestStatuses().isEmpty()) {
            whereClause.and(request.status.in(criteria.getRequestStatuses()));
        }
        
        // handle not displayed in progress requests
		if (criteria.getRequestStatuses().isEmpty()
				|| criteria.getRequestStatuses().contains(RequestStatus.IN_PROGRESS)) {
			whereClause.andAnyOf(
					criteria.getRequestStatuses().isEmpty() ? request.status.ne(RequestStatus.IN_PROGRESS)
							: request.status.in(criteria.getRequestStatuses().stream()
									.filter(status -> status != RequestStatus.IN_PROGRESS).collect(Collectors.toSet())),
					request.type.notIn(RequestType.getNotDisplayedInProgressRequestTypes()));
		}
		
        JPAQuery<RequestDetailsDTO> jpaQuery = query.select(
                Projections.constructor(RequestDetailsDTO.class,
                        request.id, 
                        request.type, 
                        request.status,
                        request.creationDate,
                        request.metadata))
                .from(request)
                .where(whereClause)
                .orderBy(request.creationDate.desc())
                .offset(criteria.getPaging().getPageNumber() * criteria.getPaging().getPageSize())
                .limit(criteria.getPaging().getPageSize());

        return RequestDetailsSearchResults.builder()
                .requestDetails(jpaQuery.fetch())
                .total(jpaQuery.fetchCount())
                .build();
    }
    
    public RequestDetailsSearchResults findReportingRequestDetailsBySearchCriteria(
            Long accountId, CompetentAuthorityEnum ca, Set<Phase> phases) {

        List<RequestType> reportingTypes = getReportingTypes();

        List<RequestDetailsDTO> existingRequests = fetchRequests(accountId, ca, reportingTypes);

        List<RequestDetailsDTO> requestDetails = addNotStartedRequests(existingRequests, reportingTypes, phases);

        return RequestDetailsSearchResults.builder()
        		.requestDetails(requestDetails)
        		.total((long) requestDetails.size())
        		.build();
    }

    /**
     * Get reporting types in fixed reverse enum declaration order
     */
    private List<RequestType> getReportingTypes() {
        List<RequestType> reportingTypes = Arrays.stream(RequestType.values())
                .filter(type -> type.getCategory() == RequestHistoryCategory.REPORTING)
                .collect(Collectors.toList());

        Collections.reverse(reportingTypes);

        return reportingTypes;
    }

    /**
     * Fetch existing requests from DB
     */
    private List<RequestDetailsDTO> fetchRequests(
            Long accountId,
            CompetentAuthorityEnum ca,
            List<RequestType> reportingTypes) {

        QRequest request = QRequest.request;

        BooleanBuilder whereClause = new BooleanBuilder()
                .and(request.type.in(reportingTypes));

        if (accountId != null) {
            whereClause.and(request.accountId.eq(accountId));
        }

        if (ca != null) {
            whereClause.and(request.competentAuthority.eq(ca));
        }

        return new JPAQuery<RequestDetailsDTO>(entityManager)
                .select(Projections.constructor(
                        RequestDetailsDTO.class,
                        request.id,
                        request.type,
                        request.status,
                        request.creationDate,
                        request.metadata))
                .from(request)
                .where(whereClause)
                .fetch();
    }

    /**
     * Missing requests are represented as NOT_STARTED for qualified phases
     */
    private List<RequestDetailsDTO> addNotStartedRequests(
            List<RequestDetailsDTO> existingRequests,
            List<RequestType> reportingTypes,
            Set<Phase> phases) {

        Map<RequestType, RequestDetailsDTO> requestsByType = existingRequests.stream()
                .collect(Collectors.toMap(
                        RequestDetailsDTO::getRequestType,
                        Function.identity()));

        List<RequestDetailsDTO> requestDetails = new ArrayList<>();

        for (RequestType type : reportingTypes) {
            RequestDetailsDTO existing = requestsByType.get(type);

            if (existing != null) {
                requestDetails.add(existing);
            } else if (phases.contains(type.getPhase())) {
                requestDetails.add(createNotStartedRequest(type));
            }
        }

        return requestDetails;
    }

    private RequestDetailsDTO createNotStartedRequest(RequestType type) {
        ReportingRequestMetadata metadata = ReportingRequestMetadata.builder()
                .phase(type.getPhase())
                .build();

        return new RequestDetailsDTO(
                null,
                type,
                RequestStatus.NOT_STARTED,
                null,
                metadata);
    }

    public Optional<RequestDetailsDTO> findRequestDetailsById(String requestId) {
        QRequest request = QRequest.request;

        JPAQuery<RequestDetailsDTO> query = new JPAQuery<>(entityManager);

        JPAQuery<RequestDetailsDTO> jpaQuery = query.select(
                Projections.constructor(RequestDetailsDTO.class,
                        request.id,
                        request.type,
                        request.status,
                        request.creationDate,
                        request.metadata))
                .from(request)
                .where(request.id.eq(requestId));

        return Optional.ofNullable(jpaQuery.fetchFirst());
    }

    public Optional<RequestDetailsDTO> findRequestDetailsByIdAndAccountId(String requestId, long accountId) {
        QRequest request = QRequest.request;

        JPAQuery<RequestDetailsDTO> query = new JPAQuery<>(entityManager);

        JPAQuery<RequestDetailsDTO> jpaQuery = query.select(
                        Projections.constructor(RequestDetailsDTO.class,
                                request.id,
                                request.type,
                                request.status,
                                request.creationDate,
                                request.metadata))
                .from(request)
                .where(request.id.eq(requestId)
                        .and(request.accountId.eq(accountId)));

        return Optional.ofNullable(jpaQuery.fetchFirst());
    }
}
