import { RequestTaskPageContentFactory } from '@common/request-task/request-task.types';

import { UpdateOrganisationAccountReviewComponent } from './components/review/update-organisation-account-review.component';

export const UPDATE_ORGANISATION_ACCOUNT_REVIEW_ROUTE_PATH = 'update-organisation-account-review';

export const UPDATE_ORGANISATION_ACCOUNT_REVIEW_TASK_HEADER = 'Review account details update';

export const REGISTERED_AT_COMPANIES_HOUSE_LABELS = {
  yes: 'Yes',
  no: 'No, the organisation is not registered and does not have a Company Registration Number',
};

export interface OrganisationDetailsChangeRow {
  field: string;
  currentValue: string[];
  changedValue: string[] | null;
}

export const updateOrganisationAccountReviewContent: RequestTaskPageContentFactory = () => ({
  header: UPDATE_ORGANISATION_ACCOUNT_REVIEW_TASK_HEADER,
  contentComponent: UpdateOrganisationAccountReviewComponent,
  hideTimeline: true,
});
