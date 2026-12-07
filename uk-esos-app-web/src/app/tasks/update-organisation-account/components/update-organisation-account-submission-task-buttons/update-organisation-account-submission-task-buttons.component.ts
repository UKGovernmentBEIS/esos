import { ChangeDetectionStrategy, Component, computed } from '@angular/core';
import { RouterLink } from '@angular/router';

import { requestTaskQuery, RequestTaskStore } from '@common/request-task/+state';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state';
import { UPDATE_ORGANISATION_ACCOUNT_ROUTE_PATH } from '@tasks/update-organisation-account/update-organisation-account-task-content';

import { ButtonDirective } from 'govuk-components';

export const SUBMISSION_TASK_BUTTONS_CONTENT = {
  submitText: 'Submit',
};

@Component({
  selector: 'esos-update-organisation-account-submission-task-buttons',
  imports: [ButtonDirective, RouterLink],
  template: `
    @if (isEditable()) {
      <div class="govuk-button-group govuk-!-margin-top-6">
        <button govukButton type="button" [disabled]="!canSubmit()" [routerLink]="submitLink">
          {{ content.submitText }}
        </button>
      </div>
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UpdateOrganisationAccountSubmissionTaskButtonsComponent {
  protected readonly content = SUBMISSION_TASK_BUTTONS_CONTENT;
  protected readonly submitLink = [UPDATE_ORGANISATION_ACCOUNT_ROUTE_PATH, 'submit'];

  isEditable = this.store.select(requestTaskQuery.selectIsEditable);
  canSubmit = computed(() => this.store.select(updateOrganisationAccountQuery.selectCanSubmit)());

  constructor(private readonly store: RequestTaskStore) {}
}
