import {
  OrganisationAccountUpdateApplicationSubmittedRequestActionPayload,
  OrganisationAccountUpdateDecisionSubmittedRequestActionPayload,
} from 'esos-api';

export type OrganisationAccountUpdateTimelinePayload =
  | OrganisationAccountUpdateApplicationSubmittedRequestActionPayload
  | OrganisationAccountUpdateDecisionSubmittedRequestActionPayload;
