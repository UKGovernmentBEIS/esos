import { requestTaskQuery, RequestTaskState } from '@common/request-task/+state';
import { createDescendingSelector, StateSelector } from '@common/store';

import { OrganisationAccountPayload } from 'esos-api';

import { requiresRegulatorApproval } from '../submit/submit.helper';
import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';
import { isUpdateOrganisationAccountCompleted } from '../update-organisation-account-task-content';

const selectPayload: StateSelector<RequestTaskState, UpdateOrganisationAccountTaskPayload> = createDescendingSelector(
  requestTaskQuery.selectRequestTaskPayload,
  (payload) => payload as UpdateOrganisationAccountTaskPayload,
);

const selectUpdatedDetails: StateSelector<RequestTaskState, OrganisationAccountPayload> = createDescendingSelector(
  selectPayload,
  (payload) => payload?.updatedDetails,
);

const selectRegistrationNumber: StateSelector<RequestTaskState, string> = createDescendingSelector(
  selectUpdatedDetails,
  (updatedDetails) => updatedDetails?.registrationNumber,
);

const selectCanSubmit: StateSelector<RequestTaskState, boolean> = createDescendingSelector(
  selectPayload,
  isUpdateOrganisationAccountCompleted,
);

const selectRequiresRegulatorApproval: StateSelector<RequestTaskState, boolean> = createDescendingSelector(
  selectPayload,
  requiresRegulatorApproval,
);

export const updateOrganisationAccountQuery = {
  selectPayload,
  selectUpdatedDetails,
  selectRegistrationNumber,
  selectCanSubmit,
  selectRequiresRegulatorApproval,
};
