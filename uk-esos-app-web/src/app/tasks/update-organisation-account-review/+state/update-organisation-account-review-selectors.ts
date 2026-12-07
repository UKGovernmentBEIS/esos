import { requestTaskQuery, RequestTaskState } from '@common/request-task/+state';
import { createDescendingSelector, StateSelector } from '@common/store';

import { OrganisationAccountPayload } from 'esos-api';

import { getOrganisationDetailsChanges } from '../update-organisation-account-review.helper';
import { UpdateOrganisationAccountReviewTaskPayload } from '../update-organisation-account-review.types';
import { OrganisationDetailsChangeRow } from '../update-organisation-account-review-task-content';

const selectPayload: StateSelector<RequestTaskState, UpdateOrganisationAccountReviewTaskPayload> =
  createDescendingSelector(
    requestTaskQuery.selectRequestTaskPayload,
    (payload) => payload as UpdateOrganisationAccountReviewTaskPayload,
  );

const selectOriginalDetails: StateSelector<RequestTaskState, OrganisationAccountPayload> = createDescendingSelector(
  selectPayload,
  (payload) => payload?.originalDetails,
);

const selectUpdatedDetails: StateSelector<RequestTaskState, OrganisationAccountPayload> = createDescendingSelector(
  selectPayload,
  (payload) => payload?.updatedDetails,
);

const selectChangeRows: StateSelector<RequestTaskState, OrganisationDetailsChangeRow[]> = createDescendingSelector(
  selectPayload,
  (payload) => getOrganisationDetailsChanges(payload?.originalDetails, payload?.updatedDetails),
);

export const updateOrganisationAccountReviewQuery = {
  selectPayload,
  selectOriginalDetails,
  selectUpdatedDetails,
  selectChangeRows,
};
