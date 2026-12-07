package uk.gov.esos.api.workflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.esos.api.workflow.bpmn.camunda.CamundaWorkflowService;
import uk.gov.esos.api.workflow.bpmn.flowable.FlowableWorkflowService;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class WorkflowTypeServiceDelegatorTest {

    @Mock
    private FlowableWorkflowService flowableWorkflowService;

    @Mock
    private CamundaWorkflowService camundaWorkflowService;

    @Mock
    private WorkflowTypeProvider workflowTypeProvider;

    @Test
    void getWorkflowEngineByType_returnsFlowable_forNotificationOfComplianceP3WhenConfigured() {
        WorkflowTypeServiceProperties properties = new WorkflowTypeServiceProperties();
        properties.setFlowableWorkflows(Set.of("NOTIFICATION_OF_COMPLIANCE_P3", "APPLICATION_EDIT_NOC", "ACTION_PLAN_P3", "PROGRESS_UPDATE_1_P3", "PROGRESS_UPDATE_2_P3", "ORGANISATION_ACCOUNT_OPENING", "ACCOUNT_CLOSURE"));

        WorkflowTypeServiceDelegator delegator = new WorkflowTypeServiceDelegator(
            flowableWorkflowService,
            camundaWorkflowService,
            workflowTypeProvider,
            properties
        );

        assertThat(delegator.getWorkflowEngineByType("NOTIFICATION_OF_COMPLIANCE_P3"))
            .isEqualTo(WorkflowEngineType.FLOWABLE);

        assertThat(delegator.getWorkflowEngineByType("APPLICATION_EDIT_NOC"))
            .isEqualTo(WorkflowEngineType.FLOWABLE);

        assertThat(delegator.getWorkflowEngineByType("ACTION_PLAN_P3"))
            .isEqualTo(WorkflowEngineType.FLOWABLE);

        assertThat(delegator.getWorkflowEngineByType("PROGRESS_UPDATE_1_P3"))
            .isEqualTo(WorkflowEngineType.FLOWABLE);

        assertThat(delegator.getWorkflowEngineByType("PROGRESS_UPDATE_2_P3"))
            .isEqualTo(WorkflowEngineType.FLOWABLE);

        assertThat(delegator.getWorkflowEngineByType("ORGANISATION_ACCOUNT_OPENING"))
            .isEqualTo(WorkflowEngineType.FLOWABLE);

        assertThat(delegator.getWorkflowEngineByType("ACCOUNT_CLOSURE"))
            .isEqualTo(WorkflowEngineType.FLOWABLE);
    }
}
