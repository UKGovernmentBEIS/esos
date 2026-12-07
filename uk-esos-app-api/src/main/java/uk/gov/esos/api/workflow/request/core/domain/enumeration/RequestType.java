package uk.gov.esos.api.workflow.request.core.domain.enumeration;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.common.domain.enumeration.AccountType;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Request Types.
 */
@Getter
public enum RequestType {

    ORGANISATION_ACCOUNT_OPENING("PROCESS_ORGANISATION_ACCOUNT_OPENING", "Organisation Account creation", RequestHistoryCategory.PERMIT, AccountType.ORGANISATION, null, false, true),

    NOTIFICATION_OF_COMPLIANCE_P3("PROCESS_NOTIFICATION_OF_COMPLIANCE_P3", "P3 Notification of compliance", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_3, true, true),

    ACTION_PLAN_P3("PROCESS_ACTION_PLAN_P3", "P3 Action plan", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_3, true, true),

    ACCOUNT_CLOSURE("PROCESS_ACCOUNT_CLOSURE", "Account closure", RequestHistoryCategory.PERMIT, AccountType.ORGANISATION, null, true, true),

    PROGRESS_UPDATE_1_P3("PROCESS_PROGRESS_UPDATE_1_P3", "P3 Progress update 1", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_3, true, true),

    PROGRESS_UPDATE_2_P3("PROCESS_PROGRESS_UPDATE_2_P3", "P3 Progress update 2", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_3, true, true),
    
    NOTIFICATION_OF_COMPLIANCE_P4("PROCESS_NOTIFICATION_OF_COMPLIANCE_P4", "P4 Notification of compliance", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_4, true, true),

    ACTION_PLAN_P4("PROCESS_ACTION_PLAN_P4", "P4 Action plan", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_4, true, true),

    PROGRESS_UPDATE_1_P4("PROCESS_PROGRESS_UPDATE_1_P4", "P4 Progress update 1", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_4, true, true),

	PROGRESS_UPDATE_2_P4("PROCESS_PROGRESS_UPDATE_2_P4", "P4 Progress update 2", RequestHistoryCategory.REPORTING, AccountType.ORGANISATION, Phase.PHASE_4, true, true),
    
	ORGANISATION_ACCOUNT_UPDATE("PROCESS_ORGANISATION_ACCOUNT_UPDATE", "Organisation Account details update", RequestHistoryCategory.PERMIT, AccountType.ORGANISATION, null, true, true),
	
	PHASE_WORKFLOWS_CLOSURE("PROCESS_PHASE_WORKFLOWS_CLOSURE", "Phase Workflows Closure", RequestHistoryCategory.CA, null, null, false, false),
	
	PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING("PROCESS_PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING", "Phase Workflows Closure Account Processing", RequestHistoryCategory.PERMIT, AccountType.ORGANISATION, null, true, true);

    /**
     * The id of the bpmn process that will be instantiated for this request type.
     */
    private final String processDefinitionId;

    /**
     * The description of the request type.
     */
    private final String description;

    private final RequestHistoryCategory category;

    private final AccountType accountType;
    
    private final Phase phase;

    private final boolean holdHistory;
    
    /**
     * Whether request is displayed when in progress status
     */
    private final boolean displayedInProgress;

    RequestType(String processDefinitionId, String description, RequestHistoryCategory category, AccountType accountType, Phase phase, boolean holdHistory, boolean displayedInProgress) {
        this.processDefinitionId = processDefinitionId;
        this.description = description;
        this.category = category;
        this.accountType = accountType;
        this.phase = phase;
        this.holdHistory = holdHistory;
        this.displayedInProgress = displayedInProgress;
    }

    public static Set<RequestType> getCascadableRequestTypes() {
        return Set.of();
    }
    
    public static Set<RequestType> getNotDisplayedInProgressRequestTypes() {
    	return Stream.of(RequestType.values())
                .filter(type -> !type.isDisplayedInProgress())
                .collect(Collectors.toSet());
    }
    
    public static Set<RequestType> getRequestTypesByCategory(RequestHistoryCategory category) {
        return Stream.of(RequestType.values())
            .filter(type -> type.getCategory() == category)
            .collect(Collectors.toSet());
    }

    public static Set<RequestType> getAvailableForAccountCreateRequestTypes(@NotNull AccountType accountType) {
        Set<RequestType> requestTypes = getAvailableForStartNewTaskRequestTypes(accountType);
        requestTypes.add(ORGANISATION_ACCOUNT_UPDATE);
        return requestTypes;
    }

    public static Set<RequestType> getAvailableForStartNewTaskRequestTypes(@NotNull AccountType accountType) {
        Set<RequestType> requestTypes = getAvailableForReportingCreateRequestTypes(accountType);
        requestTypes.add(ACCOUNT_CLOSURE);
        return requestTypes;
    }



    public static Set<RequestType> getAvailableForReportingCreateRequestTypes(@NotNull AccountType accountType) {
        Set<RequestType> requestTypes = Set.of(NOTIFICATION_OF_COMPLIANCE_P3, ACTION_PLAN_P3, PROGRESS_UPDATE_1_P3, PROGRESS_UPDATE_2_P3,
        		NOTIFICATION_OF_COMPLIANCE_P4, ACTION_PLAN_P4, PROGRESS_UPDATE_1_P4, PROGRESS_UPDATE_2_P4);


        return requestTypes.stream()
                .filter(requestType -> accountType.equals(requestType.getAccountType()))
                .collect(Collectors.toSet());
    }
    
}
