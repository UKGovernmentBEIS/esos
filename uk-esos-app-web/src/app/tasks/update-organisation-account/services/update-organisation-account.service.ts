import { ErrorHandler, inject, Injectable, signal } from '@angular/core';

import { catchError, EMPTY, map, Observable, of, tap } from 'rxjs';

import { SaveConfig, SubmitConfig, TaskService } from '@common/forms/services/task.service';
import { StepFlowManager } from '@common/forms/step-flow';
import { catchBadRequest, ErrorCodes } from '@error/business-errors';
import { accountRegistrationNumberExistsMessageError } from '@shared/errors/organisation-account-application-business-error';
import produce from 'immer';

import { FINAL_QUALIFICATION_PHASE } from '../subtasks/organisation-details/organisation-details.helper';
import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';
import { UpdateOrganisationAccountApiService } from './update-organisation-account-api.service';

export type UpdateOrganisationAccountSaveConfig = SaveConfig<UpdateOrganisationAccountTaskPayload>;
export type UpdateOrganisationAccountSubmitConfig = SubmitConfig<UpdateOrganisationAccountTaskPayload>;

@Injectable()
export class UpdateOrganisationAccountService extends TaskService<UpdateOrganisationAccountTaskPayload> {
  protected override apiService = inject(UpdateOrganisationAccountApiService);
  private readonly errorHandler = inject(ErrorHandler);

  readonly submitError = signal<string | null>(null);

  get payload(): UpdateOrganisationAccountTaskPayload {
    return this.stateService.payload;
  }

  saveSubtask(config: UpdateOrganisationAccountSaveConfig): void {
    this.saveAndContinue(config);
  }

  submitSubtask(config: UpdateOrganisationAccountSaveConfig): void {
    this.saveAndContinue(config);
  }

  submit(config: UpdateOrganisationAccountSubmitConfig): void {
    const { subtask, currentStep, route } = config;

    this.submitError.set(null);
    this.apiService
      .submit()
      .pipe(
        catchBadRequest(ErrorCodes.ACCOUNT1001, (res) => {
          this.submitError.set(res.error?.message ?? accountRegistrationNumberExistsMessageError);
          return EMPTY;
        }),
        catchError((err) => {
          this.errorHandler.handleError(err);
          return EMPTY;
        }),
      )
      .subscribe(() => this.flowManagerForSubtask(subtask)?.nextStep(currentStep, route));
  }

  /**
   * Clears the answer of the last qualification phase so that the subtask cannot be reported as completed until the
   * user walks the wizard up to its summary step again. The earlier phases are kept, since the wizard asks them again
   * on the way to the summary and their answers are still useful as prefilled values. Does nothing when there is
   * nothing to clear, to avoid sending an incomplete `updatedDetails` to the backend.
   */
  resetFinalQualificationStatus(): Observable<boolean> {
    const qualificationStatuses = this.payload?.updatedDetails?.qualificationStatuses;

    if (!qualificationStatuses?.some((status) => status.phase === FINAL_QUALIFICATION_PHASE)) {
      return of(true);
    }

    const payload = produce(this.payload, (draft: UpdateOrganisationAccountTaskPayload) => {
      draft.updatedDetails = {
        ...draft.updatedDetails,
        qualificationStatuses: qualificationStatuses.filter((status) => status.phase !== FINAL_QUALIFICATION_PHASE),
      };
    });

    this.stateService.stageForSave(payload);

    return this.apiService.save(this.stateService.stagedChanges).pipe(
      tap(() => this.stateService.setPayload(this.stateService.stagedChanges)),
      map(() => true),
    );
  }

  private saveAndContinue(config: UpdateOrganisationAccountSaveConfig): void {
    const { subtask, payload, currentStep, route, applySideEffects } = config;

    this.stateService.stageForSave(
      applySideEffects !== false ? this.sideEffects.apply(subtask, currentStep, payload) : payload,
    );

    this.apiService.save(this.stateService.stagedChanges).subscribe(() => {
      this.stateService.setPayload(this.stateService.stagedChanges);
      this.flowManagerForSubtask(subtask)?.nextStep(currentStep, route);
    });
  }

  private flowManagerForSubtask(subtask: string): StepFlowManager {
    const flowManager = this.stepFlowManagers.find((sfm) => sfm.subtask === subtask) ?? null;
    if (!flowManager) {
      console.error(`###UpdateOrganisationAccountService### :: Could not find StepFlowManager for subtask: ${subtask}`);
    }
    return flowManager;
  }
}
