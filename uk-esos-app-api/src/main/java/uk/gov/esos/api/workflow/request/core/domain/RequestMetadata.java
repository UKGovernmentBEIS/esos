package uk.gov.esos.api.workflow.request.core.domain;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestMetadataType;
import uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase3.common.domain.ActionPlanP3RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.actionplan.phase4.common.domain.ActionPlanP4RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase3.common.domain.NotificationOfComplianceP3RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.noc.phase4.common.domain.NotificationOfComplianceP4RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.common.domain.PhaseWorkflowsClosureRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.phaseworkflowsclosure.processing.domain.PhaseWorkflowsClosureAccountProcessingRequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase3.common.domain.ProgressUpdate1P3RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate1.phase4.common.domain.ProgressUpdate1P4RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase3.common.domain.ProgressUpdate2P3RequestMetadata;
import uk.gov.esos.api.workflow.request.flow.esos.progressupdate2.phase4.common.domain.ProgressUpdate2P4RequestMetadata;

@Schema(
        discriminatorMapping = {
                @DiscriminatorMapping(schema = NotificationOfComplianceP3RequestMetadata.class, value = "NOTIFICATION_OF_COMPLIANCE_P3"),
                @DiscriminatorMapping(schema = NotificationOfComplianceP4RequestMetadata.class, value = "NOTIFICATION_OF_COMPLIANCE_P4"),
                @DiscriminatorMapping(schema = ActionPlanP3RequestMetadata.class, value = "ACTION_PLAN_P3"),
                @DiscriminatorMapping(schema = ActionPlanP4RequestMetadata.class, value = "ACTION_PLAN_P4"),
                @DiscriminatorMapping(schema = ProgressUpdate1P3RequestMetadata.class, value = "PROGRESS_UPDATE_1_P3"),
                @DiscriminatorMapping(schema = ProgressUpdate2P3RequestMetadata.class, value = "PROGRESS_UPDATE_2_P3"),
                @DiscriminatorMapping(schema = ProgressUpdate1P4RequestMetadata.class, value = "PROGRESS_UPDATE_1_P4"),
                @DiscriminatorMapping(schema = ProgressUpdate2P4RequestMetadata.class, value = "PROGRESS_UPDATE_2_P4"),
                @DiscriminatorMapping(schema = PhaseWorkflowsClosureRequestMetadata.class, value = "PHASE_WORKFLOWS_CLOSURE"),
                @DiscriminatorMapping(schema = PhaseWorkflowsClosureAccountProcessingRequestMetadata.class, value = "PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING"),
        },
        discriminatorProperty = "type")
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME , include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NotificationOfComplianceP3RequestMetadata.class, name = "NOTIFICATION_OF_COMPLIANCE_P3"),
        @JsonSubTypes.Type(value = NotificationOfComplianceP4RequestMetadata.class, name = "NOTIFICATION_OF_COMPLIANCE_P4"),
        @JsonSubTypes.Type(value = ActionPlanP3RequestMetadata.class, name = "ACTION_PLAN_P3"),
        @JsonSubTypes.Type(value = ActionPlanP4RequestMetadata.class, name = "ACTION_PLAN_P4"),
        @JsonSubTypes.Type(value = ProgressUpdate1P3RequestMetadata.class, name = "PROGRESS_UPDATE_1_P3"),
        @JsonSubTypes.Type(value = ProgressUpdate2P3RequestMetadata.class, name = "PROGRESS_UPDATE_2_P3"),
        @JsonSubTypes.Type(value = ProgressUpdate1P4RequestMetadata.class, name = "PROGRESS_UPDATE_1_P4"),
        @JsonSubTypes.Type(value = ProgressUpdate2P4RequestMetadata.class, name = "PROGRESS_UPDATE_2_P4"),
        @JsonSubTypes.Type(value = PhaseWorkflowsClosureRequestMetadata.class, name = "PHASE_WORKFLOWS_CLOSURE"),
        @JsonSubTypes.Type(value = PhaseWorkflowsClosureAccountProcessingRequestMetadata.class, name = "PHASE_WORKFLOWS_CLOSURE_ACCOUNT_PROCESSING"),
})
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class RequestMetadata {

    private RequestMetadataType type;
}
