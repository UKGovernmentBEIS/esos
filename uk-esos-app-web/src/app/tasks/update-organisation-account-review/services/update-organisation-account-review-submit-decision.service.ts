import { ErrorHandler, inject, Injectable, signal } from '@angular/core';

import { catchError, EMPTY, Observable } from 'rxjs';

import { requestTaskQuery, RequestTaskStore } from '@common/request-task/+state';
import { PendingRequestService } from '@core/guards/pending-request.service';
import { catchBadRequest, ErrorCodes } from '@error/business-errors';
import { accountRegistrationNumberExistsMessageError } from '@shared/errors/organisation-account-application-business-error';

import { RequestTaskActionProcessDTO, TasksService } from 'esos-api';

@Injectable({ providedIn: 'root' })
export class UpdateOrganisationAccountReviewSubmitDecisionService {
  private readonly tasksService = inject(TasksService);
  private readonly pendingRequestService = inject(PendingRequestService);
  private readonly store = inject(RequestTaskStore);
  private readonly errorHandler = inject(ErrorHandler);

  readonly submitError = signal<string | null>(null);

  submitDecision(isAccepted: boolean, reason: string): Observable<void> {
    this.submitError.set(null);
    return this.tasksService.processRequestTaskAction(this.createDecisionAction(isAccepted, reason)).pipe(
      catchBadRequest(ErrorCodes.ACCOUNT1001, (res) => {
        this.submitError.set(res.error?.message ?? accountRegistrationNumberExistsMessageError);
        return EMPTY;
      }),
      catchError((err) => {
        this.errorHandler.handleError(err);
        return EMPTY;
      }),
      this.pendingRequestService.trackRequest(),
    );
  }

  private createDecisionAction(isAccepted: boolean, reason: string): RequestTaskActionProcessDTO {
    return {
      requestTaskId: this.store.select(requestTaskQuery.selectRequestTaskId)(),
      requestTaskActionType: 'ORGANISATION_ACCOUNT_UPDATE_REVIEW_SUBMIT_DECISION',
      requestTaskActionPayload: {
        payloadType: 'ORGANISATION_ACCOUNT_UPDATE_SUBMIT_DECISION_PAYLOAD',
        decision: isAccepted ? 'APPROVED' : 'REJECTED',
        reason,
      },
    };
  }
}
