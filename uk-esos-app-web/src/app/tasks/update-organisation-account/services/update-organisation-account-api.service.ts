import { inject, Injectable } from '@angular/core';

import { catchError, map, MonoTypeOperatorFunction, Observable, throwError } from 'rxjs';

import { TaskApiService } from '@common/forms/services/task-api.service';
import { requestTaskQuery } from '@common/request-task/+state';
import { PendingRequestService } from '@core/guards/pending-request.service';
import { BusinessErrorService } from '@error/business-error/business-error.service';
import { ErrorCode } from '@error/not-found-error';
import { taskNotFoundError } from '@shared/errors/request-task-error';

import { RequestTaskActionProcessDTO } from 'esos-api';

import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';

@Injectable()
export class UpdateOrganisationAccountApiService extends TaskApiService<UpdateOrganisationAccountTaskPayload> {
  private readonly pendingRequestService = inject(PendingRequestService);
  private readonly businessErrorService = inject(BusinessErrorService);

  save(payload: UpdateOrganisationAccountTaskPayload): Observable<void> {
    return this.service
      .processRequestTaskAction(this.createSaveAction(payload))
      .pipe(this.handleTaskNotFound(), this.pendingRequestService.trackRequest());
  }

  submit(): Observable<void> {
    return this.service
      .processRequestTaskAction(this.createEmptyPayloadAction('ORGANISATION_ACCOUNT_UPDATE_SUBMIT_APPLICATION'))
      .pipe(this.handleTaskNotFound(), this.pendingRequestService.trackRequest());
  }

  private createSaveAction(payload: UpdateOrganisationAccountTaskPayload): RequestTaskActionProcessDTO {
    return {
      requestTaskId: this.store.select(requestTaskQuery.selectRequestTaskId)(),
      requestTaskActionType: 'ORGANISATION_ACCOUNT_UPDATE_SAVE_APPLICATION',
      requestTaskActionPayload: {
        payloadType: 'ORGANISATION_ACCOUNT_UPDATE_SAVE_APPLICATION_PAYLOAD',
        updatedDetails: payload.updatedDetails,
      },
    };
  }

  private createEmptyPayloadAction(
    requestTaskActionType: RequestTaskActionProcessDTO['requestTaskActionType'],
  ): RequestTaskActionProcessDTO {
    return {
      requestTaskId: this.store.select(requestTaskQuery.selectRequestTaskId)(),
      requestTaskActionType,
      requestTaskActionPayload: { payloadType: 'EMPTY_PAYLOAD' },
    };
  }

  private handleTaskNotFound(): MonoTypeOperatorFunction<void> {
    return catchError<void, Observable<void>>((err) => {
      if (err?.error?.code === ErrorCode.NOTFOUND1001 || err?.code === ErrorCode.NOTFOUND1001) {
        return this.businessErrorService.showErrorForceNavigation(taskNotFoundError).pipe(map(() => undefined));
      }
      return throwError(() => err);
    });
  }
}
