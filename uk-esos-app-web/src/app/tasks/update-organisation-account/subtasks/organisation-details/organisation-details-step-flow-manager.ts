import { Injectable } from '@angular/core';

import { StepFlowManager } from '@common/forms/step-flow';
import { QualificationPhase } from '@shared/interfaces';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state/update-organisation-account.selectors';

import {
  ORGANISATION_DETAILS_SUBTASK_NAME,
  OrganisationDetailsStep,
  OrganisationDetailsStepUrl,
} from './organisation-details.helper';

@Injectable()
export class OrganisationDetailsStepFlowManager extends StepFlowManager {
  subtask = ORGANISATION_DETAILS_SUBTASK_NAME;

  resolveNextStepRoute(currentStep: string): string {
    switch (currentStep) {
      case OrganisationDetailsStep.REGISTRATION_NUMBER:
        return OrganisationDetailsStepUrl.DETAILS;

      case OrganisationDetailsStep.DETAILS:
        return `../${OrganisationDetailsStepUrl.LOCATION}`;

      case OrganisationDetailsStep.LOCATION:
        return `../${OrganisationDetailsStepUrl.QUALIFICATION_PHASE_3}`;

      case OrganisationDetailsStep.QUALIFICATION_PHASE_3:
        return this.isQualified('PHASE_3')
          ? `../${OrganisationDetailsStepUrl.QUALIFICATION_PHASE_4}`
          : `../${OrganisationDetailsStepUrl.QUALIFICATION_PHASE_3_REASON}`;

      case OrganisationDetailsStep.QUALIFICATION_PHASE_3_REASON:
        return `../${OrganisationDetailsStepUrl.QUALIFICATION_PHASE_4}`;

      case OrganisationDetailsStep.QUALIFICATION_PHASE_4:
        return this.isQualified('PHASE_4')
          ? `../${OrganisationDetailsStepUrl.SUMMARY}`
          : `../${OrganisationDetailsStepUrl.QUALIFICATION_PHASE_4_REASON}`;

      case OrganisationDetailsStep.QUALIFICATION_PHASE_4_REASON:
        return `../${OrganisationDetailsStepUrl.SUMMARY}`;

      case OrganisationDetailsStep.SUMMARY:
        return '../../..';

      default:
        return '../../..';
    }
  }

  private isQualified(phase: QualificationPhase): boolean {
    const updatedDetails = this.store.select(updateOrganisationAccountQuery.selectUpdatedDetails)();

    return updatedDetails?.qualificationStatuses?.find((entry) => entry.phase === phase)?.qualified !== false;
  }
}
