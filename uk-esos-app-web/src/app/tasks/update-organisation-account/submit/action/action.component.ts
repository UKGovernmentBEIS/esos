import { ChangeDetectionStrategy, Component, computed, DestroyRef, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { ReturnToTaskOrActionPageComponent } from '@common/shared/components/return-to-link';
import { PageHeadingComponent } from '@shared/page-heading/page-heading.component';
import { PendingButtonDirective } from '@shared/pending-button.directive';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';

import { ButtonDirective } from 'govuk-components';

import { SUBMIT_SUBTASK_NAME } from '../submit-step-flow-manager';

export const SUBMIT_ACTION_CONTENT = {
  regulatorApproval: {
    title: 'Submit to regulator',
    body: 'Your account details update will be sent directly to your regulator.',
    submitText: 'Confirm and send',
  },
  noRegulatorApproval: {
    title: 'Submit updates',
    body: 'Your account details update will be successfully submitted.',
    submitText: 'Submit',
  },
};

@Component({
  selector: 'esos-update-organisation-account-submit-action',
  imports: [ButtonDirective, PendingButtonDirective, PageHeadingComponent, ReturnToTaskOrActionPageComponent],
  templateUrl: './action.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UpdateOrganisationAccountSubmitActionComponent {
  protected readonly requiresRegulatorApproval = this.store.select(
    updateOrganisationAccountQuery.selectRequiresRegulatorApproval,
  );

  protected readonly content = computed(() =>
    this.requiresRegulatorApproval()
      ? SUBMIT_ACTION_CONTENT.regulatorApproval
      : SUBMIT_ACTION_CONTENT.noRegulatorApproval,
  );

  protected readonly submitError = this.service.submitError;

  constructor(
    private readonly service: UpdateOrganisationAccountService,
    private readonly route: ActivatedRoute,
    private readonly store: RequestTaskStore,
  ) {
    inject(DestroyRef).onDestroy(() => this.service.submitError.set(null));
  }

  onSubmit(): void {
    this.service.submit({
      subtask: SUBMIT_SUBTASK_NAME,
      currentStep: 'action',
      route: this.route,
    });
  }
}
