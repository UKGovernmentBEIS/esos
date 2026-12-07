import { OrganisationAccountPayload } from 'esos-api';

import { mockUpdatedDetails } from '../testing/mock-data';
import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';
import { requiresRegulatorApproval } from './submit.helper';

describe('requiresRegulatorApproval', () => {
  const buildPayload = (
    originalDetails: Partial<OrganisationAccountPayload>,
    updatedDetails: Partial<OrganisationAccountPayload>,
  ): UpdateOrganisationAccountTaskPayload =>
    ({
      originalDetails: { ...mockUpdatedDetails, ...originalDetails },
      updatedDetails: { ...mockUpdatedDetails, ...updatedDetails },
    }) as UpdateOrganisationAccountTaskPayload;

  it('should return false when nothing changed', () => {
    expect(requiresRegulatorApproval(buildPayload({}, {}))).toEqual(false);
  });

  it('should return false when the original details are missing', () => {
    expect(
      requiresRegulatorApproval({ updatedDetails: mockUpdatedDetails } as UpdateOrganisationAccountTaskPayload),
    ).toEqual(false);
  });

  it('should return true when the Companies House answer changed', () => {
    expect(requiresRegulatorApproval(buildPayload({ registrationNumber: '12345678' }, {}))).toEqual(false);
    expect(
      requiresRegulatorApproval(buildPayload({ registrationNumber: '12345678' }, { registrationNumber: undefined })),
    ).toEqual(true);
  });

  it('should return true when the registration number changed', () => {
    expect(
      requiresRegulatorApproval(buildPayload({ registrationNumber: '12345678' }, { registrationNumber: '87654321' })),
    ).toEqual(true);
  });

  it.each([['PHASE_3' as const], ['PHASE_4' as const]])(
    'should return true when the %s qualification answer changed',
    (phase) => {
      expect(
        requiresRegulatorApproval(
          buildPayload(
            { qualificationStatuses: [{ phase, qualified: true }] },
            { qualificationStatuses: [{ phase, qualified: false }] },
          ),
        ),
      ).toEqual(true);
    },
  );

  it('should return false when only the qualification reason changed', () => {
    expect(
      requiresRegulatorApproval(
        buildPayload(
          {
            qualificationStatuses: [
              { phase: 'PHASE_3', qualified: false, reason: 'Original reason' },
              { phase: 'PHASE_4', qualified: false, reason: 'Original reason' },
            ],
          },
          {
            qualificationStatuses: [
              { phase: 'PHASE_3', qualified: false, reason: 'Updated reason' },
              { phase: 'PHASE_4', qualified: false, reason: 'Updated reason' },
            ],
          },
        ),
      ),
    ).toEqual(false);
  });
});
