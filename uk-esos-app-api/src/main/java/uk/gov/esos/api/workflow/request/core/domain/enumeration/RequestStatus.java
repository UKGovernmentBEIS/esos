package uk.gov.esos.api.workflow.request.core.domain.enumeration;

/**
 * Request Statuses
 */
public enum RequestStatus {
	NOT_STARTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    WITHDRAWN,
    APPROVED,
    REJECTED,
    CLOSED,
    EXEMPT,
    TERMINATED,
    DISCONTINUED,
    COMPLETED_WITH_FAILURES
}
