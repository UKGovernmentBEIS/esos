import { TestBed } from '@angular/core/testing';

import { RequestTaskStore } from '@common/request-task/+state';
import { TaskItemStatus } from '@tasks/task-item-status';

import { QualificationStatusDTO } from 'esos-api';

import { mockStateBuild } from '../testing/mock-data';
import { getStatusForSubtask } from '../update-organisation-account-task-content';
import { updateOrganisationAccountQuery } from './update-organisation-account.selectors';
import { UpdateOrganisationAccountTaskStateProvider } from './update-organisation-account.state.provider';

describe('UpdateOrganisationAccountTaskStateProvider', () => {
  let provider: UpdateOrganisationAccountTaskStateProvider;
  let store: RequestTaskStore;

  const phase3: QualificationStatusDTO = { phase: 'PHASE_3', qualified: true };
  const originalStatuses: QualificationStatusDTO[] = [
    { phase: 'PHASE_3', qualified: false, reason: 'Original phase 3 reason' },
    { phase: 'PHASE_4', qualified: false, reason: 'Original phase 4 reason' },
  ];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [RequestTaskStore, UpdateOrganisationAccountTaskStateProvider],
    });

    store = TestBed.inject(RequestTaskStore);
    provider = TestBed.inject(UpdateOrganisationAccountTaskStateProvider);
  });

  describe('qualificationStatus', () => {
    it('prefills an unanswered phase from the current account details', () => {
      store.setState(mockStateBuild({ qualificationStatuses: [phase3] }, { qualificationStatuses: originalStatuses }));

      expect(provider.qualificationStatus).toEqual([
        { phase: 'PHASE_3', qualified: true, reason: null },
        { phase: 'PHASE_4', qualified: false, reason: 'Original phase 4 reason' },
      ]);
    });

    it('does not let the prefilled phase complete the subtask', () => {
      store.setState(
        mockStateBuild(
          { qualificationStatuses: [phase3] },
          { name: 'Original organisation name', qualificationStatuses: originalStatuses },
        ),
      );

      const payload = store.select(updateOrganisationAccountQuery.selectPayload)();

      expect(provider.qualificationStatus).toHaveLength(2);
      expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.IN_PROGRESS);
    });

    it('keeps the answers given in this task over the current account details', () => {
      const answered: QualificationStatusDTO[] = [
        phase3,
        { phase: 'PHASE_4', qualified: false, reason: 'Updated phase 4 reason' },
      ];
      store.setState(mockStateBuild({ qualificationStatuses: answered }, { qualificationStatuses: originalStatuses }));

      expect(provider.qualificationStatus).toEqual([
        { phase: 'PHASE_3', qualified: true, reason: null },
        { phase: 'PHASE_4', qualified: false, reason: 'Updated phase 4 reason' },
      ]);
    });
  });
});
