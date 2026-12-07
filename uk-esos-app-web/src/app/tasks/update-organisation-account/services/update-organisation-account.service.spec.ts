import { TestBed } from '@angular/core/testing';

import { of } from 'rxjs';

import { TaskApiService } from '@common/forms/services/task-api.service';
import { TaskStateService } from '@common/forms/services/task-state.service';
import { SIDE_EFFECTS, SideEffectsHandler } from '@common/forms/side-effects';
import { STEP_FLOW_MANAGERS } from '@common/forms/step-flow/step-flow.providers';
import { RequestTaskStore } from '@common/request-task/+state';
import { MockType } from '@testing';

import { UpdateOrganisationAccountStateService } from '../+state/update-organisation-account-state.service';
import { mockAnsweredQualificationStatuses, mockStateBuild } from '../testing/mock-data';
import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';
import { UpdateOrganisationAccountService } from './update-organisation-account.service';
import { UpdateOrganisationAccountApiService } from './update-organisation-account-api.service';

describe('UpdateOrganisationAccountService', () => {
  let service: UpdateOrganisationAccountService;
  let store: RequestTaskStore;

  const apiService: MockType<UpdateOrganisationAccountApiService> = {
    save: jest.fn().mockReturnValue(of(undefined)),
  };

  const savedPayload = (): UpdateOrganisationAccountTaskPayload => apiService.save.mock.calls[0][0];

  beforeEach(() => {
    apiService.save.mockClear();

    TestBed.configureTestingModule({
      providers: [
        RequestTaskStore,
        SideEffectsHandler,
        UpdateOrganisationAccountService,
        { provide: SIDE_EFFECTS, useValue: [] },
        { provide: STEP_FLOW_MANAGERS, useValue: [] },
        { provide: TaskStateService, useClass: UpdateOrganisationAccountStateService },
        { provide: UpdateOrganisationAccountApiService, useValue: apiService },
        { provide: TaskApiService, useExisting: UpdateOrganisationAccountApiService },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    service = TestBed.inject(UpdateOrganisationAccountService);
  });

  describe('resetFinalQualificationStatus', () => {
    it('removes only the last qualification phase', (done) => {
      store.setState(mockStateBuild({ qualificationStatuses: mockAnsweredQualificationStatuses }));

      service.resetFinalQualificationStatus().subscribe((result) => {
        expect(result).toBe(true);
        expect(savedPayload().updatedDetails.qualificationStatuses).toEqual([{ phase: 'PHASE_3', qualified: true }]);
        expect(service.payload.updatedDetails.qualificationStatuses).toEqual([{ phase: 'PHASE_3', qualified: true }]);
        done();
      });
    });

    it('keeps the remaining details untouched', (done) => {
      store.setState(mockStateBuild({ qualificationStatuses: mockAnsweredQualificationStatuses }));

      service.resetFinalQualificationStatus().subscribe(() => {
        expect(savedPayload().updatedDetails).toEqual(
          expect.objectContaining({ name: 'Mock organisation name', registrationNumber: '12345678' }),
        );
        done();
      });
    });

    it('does not save when the last qualification phase is not answered', (done) => {
      store.setState(mockStateBuild({ qualificationStatuses: [{ phase: 'PHASE_3', qualified: true }] }));

      service.resetFinalQualificationStatus().subscribe((result) => {
        expect(result).toBe(true);
        expect(apiService.save).not.toHaveBeenCalled();
        done();
      });
    });

    it('does not save when there are no updated details yet', (done) => {
      store.setState(mockStateBuild({ qualificationStatuses: undefined }));

      service.resetFinalQualificationStatus().subscribe((result) => {
        expect(result).toBe(true);
        expect(apiService.save).not.toHaveBeenCalled();
        done();
      });
    });
  });
});
