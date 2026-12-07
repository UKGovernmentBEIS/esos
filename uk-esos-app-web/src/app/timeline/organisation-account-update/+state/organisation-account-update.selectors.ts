import { requestActionQuery, RequestActionState } from '@common/request-action/+state';
import { createDescendingSelector, StateSelector } from '@common/store';

import {
  OrganisationAccountPayload,
  OrganisationAccountUpdateDecisionPayload,
  OrganisationAccountUpdateDecisionSubmittedRequestActionPayload,
} from 'esos-api';

import { OrganisationAccountUpdateTimelinePayload } from './organisation-account-update.types';

const selectPayload: StateSelector<RequestActionState, OrganisationAccountUpdateTimelinePayload> =
  createDescendingSelector(
    requestActionQuery.selectActionPayload,
    (payload) => payload as OrganisationAccountUpdateTimelinePayload,
  );

const selectUpdatedDetails: StateSelector<RequestActionState, OrganisationAccountPayload> = createDescendingSelector(
  selectPayload,
  (payload) => payload?.updatedDetails,
);

const selectDecision: StateSelector<RequestActionState, OrganisationAccountUpdateDecisionPayload> =
  createDescendingSelector(
    selectPayload,
    (payload) => (payload as OrganisationAccountUpdateDecisionSubmittedRequestActionPayload)?.decision,
  );

export const organisationAccountUpdateTimelineQuery = {
  selectPayload,
  selectUpdatedDetails,
  selectDecision,
};
