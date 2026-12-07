import { Injector } from '@angular/core';

import { RequestTaskStore } from '@common/request-task/+state';
import { RequestTaskPageContentFactory } from '@common/request-task/request-task.types';
import { TaskItemStatus } from '@tasks/task-item-status';
import { isEqual, isNil, isPlainObject, omitBy, sortBy } from 'lodash-es';

import { QualificationStatusDTO } from 'esos-api';

import { updateOrganisationAccountQuery } from './+state/update-organisation-account.selectors';
import { UpdateOrganisationAccountSubmissionTaskButtonsComponent } from './components';
import {
  ORGANISATION_DETAILS_SUBTASK_NAME,
  ORGANISATION_DETAILS_SUBTASK_PATH,
} from './subtasks/organisation-details/organisation-details.helper';
import {
  UpdateOrganisationAccountTaskPayload,
  UpdateOrganisationAccountUpdatedDetails,
} from './update-organisation-account.types';

export const UPDATE_ORGANISATION_ACCOUNT_ROUTE_PATH = 'update-organisation-account';

export const UPDATE_ORGANISATION_ACCOUNT_TASK_HEADER = 'Account details update';

export const UPDATE_ORGANISATION_ACCOUNT_SECTION_TITLE = 'Update account details';

export const ORGANISATION_DETAILS_SUBTASK_TITLE = 'Update organisation details';

export const UPDATE_ORGANISATION_ACCOUNT_WARNING_MESSAGE =
  'At least one field must be updated before submitting, or the task can be cancelled.';

export const updateOrganisationAccountTaskContent: RequestTaskPageContentFactory = (injector: Injector) => {
  const store = injector.get(RequestTaskStore);
  const payload = store.select(updateOrganisationAccountQuery.selectPayload)();
  return {
    header: UPDATE_ORGANISATION_ACCOUNT_TASK_HEADER,
    preContentComponent: UpdateOrganisationAccountSubmissionTaskButtonsComponent,
    sections: getSections(payload),
    warningMessage: isUpdateOrganisationAccountCompleted(payload)
      ? undefined
      : UPDATE_ORGANISATION_ACCOUNT_WARNING_MESSAGE,
  };
};

export function isUpdateOrganisationAccountCompleted(payload: UpdateOrganisationAccountTaskPayload): boolean {
  return getSections(payload)
    .flatMap((section) => section.tasks)
    .every((subtask) => subtask.status === TaskItemStatus.COMPLETED);
}

const canonicalize = (value: unknown): unknown => {
  if (Array.isArray(value)) {
    return sortBy(value.map(canonicalize), (item) => JSON.stringify(item));
  }

  if (isPlainObject(value)) {
    const cleaned = omitBy(value as Record<string, unknown>, isNil);

    return Object.fromEntries(
      Object.keys(cleaned)
        .sort((a, b) => a.localeCompare(b))
        .map((key) => [key, canonicalize(cleaned[key])]),
    );
  }

  return value;
};

const QUALIFICATION_PHASES: QualificationStatusDTO['phase'][] = ['PHASE_3', 'PHASE_4'];

export function hasUpdateOrganisationAccountChanges(payload: UpdateOrganisationAccountTaskPayload): boolean {
  return !isEqual(canonicalize(payload?.updatedDetails), canonicalize(payload?.originalDetails));
}

/**
 * The qualification steps are the last ones before the summary, and they are the only steps writing to
 * `qualificationStatuses`. Since the answer of the last phase is cleared when the wizard is entered from its first
 * step, having an answer for every phase is the evidence that the whole wizard, summary included, has been walked
 * through.
 */
export function hasAnsweredAllQualificationPhases(updatedDetails: UpdateOrganisationAccountUpdatedDetails): boolean {
  return QUALIFICATION_PHASES.every((phase) => {
    const entry = updatedDetails?.qualificationStatuses?.find((status) => status.phase === phase);

    return entry?.qualified === true || (entry?.qualified === false && !!entry.reason);
  });
}

export function getStatusForSubtask(payload: UpdateOrganisationAccountTaskPayload): TaskItemStatus {
  return hasUpdateOrganisationAccountChanges(payload) && hasAnsweredAllQualificationPhases(payload?.updatedDetails)
    ? TaskItemStatus.COMPLETED
    : TaskItemStatus.IN_PROGRESS;
}

const getSections = (payload: UpdateOrganisationAccountTaskPayload) => [
  {
    title: UPDATE_ORGANISATION_ACCOUNT_SECTION_TITLE,
    tasks: [
      {
        name: ORGANISATION_DETAILS_SUBTASK_NAME,
        status: getStatusForSubtask(payload),
        linkText: ORGANISATION_DETAILS_SUBTASK_TITLE,
        link: `${UPDATE_ORGANISATION_ACCOUNT_ROUTE_PATH}/${ORGANISATION_DETAILS_SUBTASK_PATH}`,
      },
    ],
  },
];
