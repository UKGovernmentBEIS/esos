import { Injectable } from '@angular/core';

import { StepFlowManager } from '@common/forms/step-flow';

export const SUBMIT_SUBTASK_NAME = 'submit';

@Injectable()
export class UpdateOrganisationAccountSubmitStepFlowManager extends StepFlowManager {
  subtask = SUBMIT_SUBTASK_NAME;

  override resolveNextStepRoute(currentStep: string): string {
    return currentStep === 'action' ? './confirmation' : '../..';
  }
}
