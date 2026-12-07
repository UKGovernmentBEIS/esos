import { TaskItemStatus } from '@tasks/task-item-status';

import { mockAnsweredQualificationStatuses, mockUpdatedDetails } from './testing/mock-data';
import { UpdateOrganisationAccountTaskPayload } from './update-organisation-account.types';
import { getStatusForSubtask } from './update-organisation-account-task-content';

const buildPayload = (
  updatedDetails: Partial<typeof mockUpdatedDetails>,
  originalDetails: Partial<typeof mockUpdatedDetails> = {},
) =>
  ({
    updatedDetails: { ...mockUpdatedDetails, ...updatedDetails },
    originalDetails: { ...mockUpdatedDetails, ...originalDetails },
  }) as UpdateOrganisationAccountTaskPayload;

describe('getStatusForSubtask', () => {
  it('is completed when something changed and every qualification phase is answered', () => {
    const payload = buildPayload({ name: 'Updated name', qualificationStatuses: mockAnsweredQualificationStatuses });

    expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.COMPLETED);
  });

  it('is in progress when nothing changed', () => {
    const payload = buildPayload(
      { qualificationStatuses: mockAnsweredQualificationStatuses },
      { qualificationStatuses: mockAnsweredQualificationStatuses },
    );

    expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.IN_PROGRESS);
  });

  it('is in progress when the wizard was abandoned before the qualification steps', () => {
    const payload = buildPayload({ name: 'Updated name', qualificationStatuses: [] });

    expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.IN_PROGRESS);
  });

  it('is in progress when only one qualification phase is answered', () => {
    const payload = buildPayload({
      name: 'Updated name',
      qualificationStatuses: [{ phase: 'PHASE_3', qualified: true }],
    });

    expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.IN_PROGRESS);
  });

  it('is in progress when a non qualifying phase has no reason yet', () => {
    const payload = buildPayload({
      name: 'Updated name',
      qualificationStatuses: [
        { phase: 'PHASE_3', qualified: true },
        { phase: 'PHASE_4', qualified: false },
      ],
    });

    expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.IN_PROGRESS);
  });

  it('is completed when a non qualifying phase has a reason', () => {
    const payload = buildPayload({
      name: 'Updated name',
      qualificationStatuses: [
        { phase: 'PHASE_3', qualified: true },
        { phase: 'PHASE_4', qualified: false, reason: 'Mock reason' },
      ],
    });

    expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.COMPLETED);
  });
});
