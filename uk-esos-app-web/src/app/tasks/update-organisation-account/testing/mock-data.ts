import { RequestTaskState } from '@common/request-task/+state';
import { mockRequestTask } from '@common/request-task/testing/mock-data';
import produce from 'immer';

import { OrganisationAccountPayload, QualificationStatusDTO } from 'esos-api';

import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';

export const mockAnsweredQualificationStatuses: QualificationStatusDTO[] = [
  { phase: 'PHASE_3', qualified: true },
  { phase: 'PHASE_4', qualified: true },
];

export const mockUpdatedDetails: OrganisationAccountPayload = {
  name: 'Mock organisation name',
  competentAuthority: 'ENGLAND',
  registrationNumber: '12345678',
  line1: 'Mock line 1',
  line2: 'Mock line 2',
  city: 'Mock city',
  county: 'Mock county',
  postcode: 'AB1 2CD',
  type: 'SIC',
  codes: ['01110'],
  qualificationStatuses: [],
};

export const mockUpdateOrganisationAccountPayload = {
  payloadType: 'ORGANISATION_ACCOUNT_UPDATE_APPLICATION_PAYLOAD',
  updatedDetails: mockUpdatedDetails,
} as unknown as UpdateOrganisationAccountTaskPayload;

export const mockUpdateOrganisationAccountRequestTask = {
  ...mockRequestTask,
  requestTaskItem: {
    ...mockRequestTask.requestTaskItem,
    requestTask: {
      ...mockRequestTask.requestTaskItem.requestTask,
      type: 'ORGANISATION_ACCOUNT_UPDATE_APPLICATION',
      payload: mockUpdateOrganisationAccountPayload,
    },
  },
} as unknown as RequestTaskState;

export const mockStateBuild = (
  updatedDetails?: Partial<OrganisationAccountPayload>,
  originalDetails?: Partial<OrganisationAccountPayload>,
): RequestTaskState => {
  return {
    ...mockUpdateOrganisationAccountRequestTask,
    requestTaskItem: produce(mockUpdateOrganisationAccountRequestTask.requestTaskItem, (requestTaskItem) => {
      const payload = requestTaskItem.requestTask.payload as UpdateOrganisationAccountTaskPayload;

      payload.updatedDetails = { ...payload.updatedDetails, ...updatedDetails } as OrganisationAccountPayload;

      if (originalDetails) {
        payload.originalDetails = { ...mockUpdatedDetails, ...originalDetails } as OrganisationAccountPayload;
      }
    }),
  };
};
