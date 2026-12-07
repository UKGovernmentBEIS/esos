import { StepFlowManager } from '@common/forms/step-flow';
import { notificationQuery } from '@tasks/notification/+state/notification.selectors';

import {
  COMPLIANCE_ROUTE_SUB_TASK,
  CurrentStep,
  showComplianceRouteQuestions,
  WizardStep,
} from './compliance-route.helper';
import { isWizardCompleted } from './compliance-route-wizard-steps';

const getDataEstimatedNextStep = (complianceRoute: any, category: any, energyAudits: any): string => {
  if (isWizardCompleted(complianceRoute, category, energyAudits)) {
    return WizardStep.SUMMARY;
  }
  return showComplianceRouteQuestions(category, energyAudits)
    ? `../${WizardStep.TWELVE_MONTHS_VERIFIABLE_DATA}`
    : `../${WizardStep.ESTIMATION_METHODS_RECORDED}`;
};

const getTwelveMonthsVerifiableDataNextStep = (complianceRoute: any, category: any, energyAudits: any): string => {
  return !isWizardCompleted(complianceRoute, category, energyAudits)
    ? `../${WizardStep.ESTIMATION_METHODS_RECORDED}`
    : WizardStep.SUMMARY;
};

const getEstimationMethodsNextStep = (complianceRoute: any, category: any, energyAudits: any): string => {
  if (isWizardCompleted(complianceRoute, category, energyAudits)) {
    return WizardStep.SUMMARY;
  }
  return showComplianceRouteQuestions(category, energyAudits)
    ? `../${WizardStep.ENERGY_CONSUMPTION_PROFILING}`
    : `../${WizardStep.PROHIBITED_DISCLOSING}`;
};

const getEnergyConsumptionProfilingNextStep = (
  complianceRoute: any,
  category: any,
  energyAudits: any,
  energyConsumptionProfilingUsed: string,
): string => {
  if (isWizardCompleted(complianceRoute, category, energyAudits)) {
    return WizardStep.SUMMARY;
  }
  return energyConsumptionProfilingUsed === 'YES'
    ? `../${WizardStep.ENERGY_CONSUMPTION_PROFILING_METHODS_RECORDED}`
    : `../${WizardStep.ENERGY_CONSUMPTION_PROFILING_NOT_USED_RECORDED}`;
};

const getProfilingRecordedNextStep = (complianceRoute: any, category: any, energyAudits: any): string => {
  return !isWizardCompleted(complianceRoute, category, energyAudits)
    ? `../${WizardStep.ENERGY_AUDITS}`
    : WizardStep.SUMMARY;
};

const getEnergyAuditsNextStep = (complianceRoute: any, category: any, energyAudits: any): string => {
  return !isWizardCompleted(complianceRoute, category, energyAudits)
    ? `../${WizardStep.PROHIBITED_DISCLOSING}`
    : WizardStep.SUMMARY;
};

const getProhibitedDisclosingNextStep = (
  complianceRoute: any,
  category: any,
  energyAudits: any,
  partsProhibitedFromDisclosingExist: boolean,
): string => {
  if (!isWizardCompleted(complianceRoute, category, energyAudits) && partsProhibitedFromDisclosingExist) {
    return `../${WizardStep.PROHIBITED_DISCLOSING_PARTS}`;
  }
  return WizardStep.SUMMARY;
};

const getProhibitedDisclosingPartsNextStep = (complianceRoute: any, category: any, energyAudits: any): string => {
  return !isWizardCompleted(complianceRoute, category, energyAudits)
    ? `../${WizardStep.PROHIBITED_DISCLOSING_REASON}`
    : WizardStep.SUMMARY;
};

export class ComplianceRouteStepFlowManager extends StepFlowManager {
  override subtask = COMPLIANCE_ROUTE_SUB_TASK;

  override resolveNextStepRoute(currentStep: string): string {
    const complianceRoute = this.store.select(notificationQuery.selectComplianceRoute)();
    const category = this.store.select(notificationQuery.selectReportingObligationCategory)();
    const energyAudits = this.store.select(notificationQuery.selectReportingObligation)().reportingObligationDetails
      .complianceRouteDistribution.energyAuditsPct;
    const energyConsumptionProfilingUsed = complianceRoute?.energyConsumptionProfilingUsed;
    const partsProhibitedFromDisclosingExist = complianceRoute?.partsProhibitedFromDisclosingExist;

    switch (currentStep) {
      case CurrentStep.DATA_ESTIMATED:
        return getDataEstimatedNextStep(complianceRoute, category, energyAudits);

      case CurrentStep.TWELVE_MONTHS_VERIFIABLE_DATA:
        return getTwelveMonthsVerifiableDataNextStep(complianceRoute, category, energyAudits);

      case CurrentStep.ESTIMATION_METHODS_RECORDED:
        return getEstimationMethodsNextStep(complianceRoute, category, energyAudits);

      case CurrentStep.ENERGY_CONSUMPTION_PROFILING:
        return getEnergyConsumptionProfilingNextStep(
          complianceRoute,
          category,
          energyAudits,
          energyConsumptionProfilingUsed,
        );

      case CurrentStep.ENERGY_CONSUMPTION_PROFILING_METHODS_RECORDED:
      case CurrentStep.ENERGY_CONSUMPTION_PROFILING_NOT_USED_RECORDED:
        return getProfilingRecordedNextStep(complianceRoute, category, energyAudits);

      case CurrentStep.ENERGY_AUDITS:
        return getEnergyAuditsNextStep(complianceRoute, category, energyAudits);

      case CurrentStep.ADD_ENERGY_AUDIT:
      case CurrentStep.REMOVE_ENERGY_AUDIT:
        return `../${WizardStep.ENERGY_AUDITS}`;

      case CurrentStep.EDIT_ENERGY_AUDIT:
        return `../../${WizardStep.ENERGY_AUDITS}`;

      case CurrentStep.REMOVE_ENERGY_AUDIT_SUMMARY:
        return './';

      case CurrentStep.PROHIBITED_DISCLOSING:
        return getProhibitedDisclosingNextStep(
          complianceRoute,
          category,
          energyAudits,
          partsProhibitedFromDisclosingExist,
        );

      case CurrentStep.PROHIBITED_DISCLOSING_PARTS:
        return getProhibitedDisclosingPartsNextStep(complianceRoute, category, energyAudits);

      case CurrentStep.PROHIBITED_DISCLOSING_REASON:
        return WizardStep.SUMMARY;

      default:
        return '../../';
    }
  }
}
