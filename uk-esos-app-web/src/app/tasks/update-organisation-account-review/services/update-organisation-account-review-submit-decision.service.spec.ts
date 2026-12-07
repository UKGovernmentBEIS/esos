import { HttpErrorResponse } from '@angular/common/http';
import { ErrorHandler } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { of, throwError } from 'rxjs';

import { RequestTaskStore } from '@common/request-task/+state';
import { BusinessErrorService } from '@error/business-error/business-error.service';
import { ErrorCodes } from '@error/business-errors';
import { accountRegistrationNumberExistsMessageError } from '@shared/errors/organisation-account-application-business-error';
import { MockType } from '@testing';

import { RequestTaskItemDTO, TasksService } from 'esos-api';

import { UpdateOrganisationAccountReviewSubmitDecisionService } from './update-organisation-account-review-submit-decision.service';

describe('UpdateOrganisationAccountReviewSubmitDecisionService', () => {
  let service: UpdateOrganisationAccountReviewSubmitDecisionService;
  let store: RequestTaskStore;

  const tasksService: MockType<TasksService> = {
    processRequestTaskAction: jest.fn().mockReturnValue(of(undefined)),
  };

  const businessErrorService: MockType<BusinessErrorService> = {
    showError: jest.fn().mockReturnValue(throwError(() => new Error('BUSINESS_ERROR'))),
  };

  const errorHandler: MockType<ErrorHandler> = {
    handleError: jest.fn(),
  };

  beforeEach(() => {
    jest.clearAllMocks();
    tasksService.processRequestTaskAction.mockReturnValue(of(undefined));

    TestBed.configureTestingModule({
      providers: [
        { provide: TasksService, useValue: tasksService },
        { provide: BusinessErrorService, useValue: businessErrorService },
        { provide: ErrorHandler, useValue: errorHandler },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setRequestTaskItem({ requestTask: { id: 1 } } as Partial<RequestTaskItemDTO>);

    service = TestBed.inject(UpdateOrganisationAccountReviewSubmitDecisionService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should send an APPROVED decision for the current task', (done) => {
    service.submitDecision(true, 'TEST_ACCEPTANCE_REASON').subscribe(() => {
      expect(tasksService.processRequestTaskAction).toHaveBeenCalledWith({
        requestTaskId: 1,
        requestTaskActionType: 'ORGANISATION_ACCOUNT_UPDATE_REVIEW_SUBMIT_DECISION',
        requestTaskActionPayload: {
          payloadType: 'ORGANISATION_ACCOUNT_UPDATE_SUBMIT_DECISION_PAYLOAD',
          decision: 'APPROVED',
          reason: 'TEST_ACCEPTANCE_REASON',
        },
      });
      done();
    });
  });

  it('should send a REJECTED decision for the current task', (done) => {
    service.submitDecision(false, 'TEST_REJECTION_REASON').subscribe(() => {
      expect(tasksService.processRequestTaskAction).toHaveBeenCalledWith(
        expect.objectContaining({
          requestTaskActionPayload: expect.objectContaining({
            decision: 'REJECTED',
            reason: 'TEST_REJECTION_REASON',
          }),
        }),
      );
      done();
    });
  });

  it('should set the submit error from the response on duplicate registration number', (done) => {
    tasksService.processRequestTaskAction.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 400,
            error: { code: ErrorCodes.ACCOUNT1001, message: 'TEST_ERROR_MESSAGE' },
          }),
      ),
    );

    const next = jest.fn();
    service.submitDecision(true, 'TEST_ACCEPTANCE_REASON').subscribe({
      next,
      complete: () => {
        expect(next).not.toHaveBeenCalled();
        expect(service.submitError()).toEqual('TEST_ERROR_MESSAGE');
        expect(businessErrorService.showError).not.toHaveBeenCalled();
        done();
      },
    });
  });

  it('should fall back to the default message when the response has none', (done) => {
    tasksService.processRequestTaskAction.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 400, error: { code: ErrorCodes.ACCOUNT1001 } })),
    );

    service.submitDecision(true, 'TEST_ACCEPTANCE_REASON').subscribe({
      complete: () => {
        expect(service.submitError()).toEqual(accountRegistrationNumberExistsMessageError);
        done();
      },
    });
  });

  it('should clear a previous submit error on a new submission', (done) => {
    service.submitError.set('PREVIOUS_ERROR');

    service.submitDecision(true, 'TEST_ACCEPTANCE_REASON').subscribe(() => {
      expect(service.submitError()).toBeNull();
      done();
    });
  });

  it('should delegate unrelated errors to the global error handler', (done) => {
    const error = new HttpErrorResponse({ status: 500, error: { code: 'SOMETHING_ELSE' } });
    tasksService.processRequestTaskAction.mockReturnValue(throwError(() => error));

    service.submitDecision(true, 'TEST_ACCEPTANCE_REASON').subscribe({
      complete: () => {
        expect(errorHandler.handleError).toHaveBeenCalledWith(error);
        expect(businessErrorService.showError).not.toHaveBeenCalled();
        expect(service.submitError()).toBeNull();
        done();
      },
    });
  });
});
