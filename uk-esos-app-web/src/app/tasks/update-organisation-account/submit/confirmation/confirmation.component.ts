import { NgTemplateOutlet } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed } from '@angular/core';
import { RouterLink } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state';

import { LinkDirective, PanelComponent } from 'govuk-components';

export const SUBMIT_CONFIRMATION_CONTENT = {
  regulatorApproval: {
    title: 'Account details change sent to regulator for review',
  },
  noRegulatorApproval: {
    title: 'Account details change updated successfully',
  },
  whatHappensNextHeading: 'What happens next',
};

@Component({
  selector: 'esos-update-organisation-account-submit-confirmation',
  imports: [NgTemplateOutlet, LinkDirective, RouterLink, PanelComponent],
  template: `
    <div class="govuk-grid-row">
      <div class="govuk-grid-column-two-thirds">
        <govuk-panel>{{ panelTitle() }}</govuk-panel>
        <ng-container *ngTemplateOutlet="requiresRegulatorApproval() ? requiresRegulatorBody : null" />
        <a govukLink routerLink="/dashboard">Return to dashboard</a>
      </div>
    </div>

    <ng-template #requiresRegulatorBody>
      <h3 class="govuk-heading-m">What happens next</h3>
      <p class="govuk-body">Your regulator will review your change for the organisation account details.</p>
      <p class="govuk-body">You'll receive an email to confirm whether your request has been approved.</p>
    </ng-template>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UpdateOrganisationAccountSubmitConfirmationComponent {
  protected readonly content = SUBMIT_CONFIRMATION_CONTENT;

  requiresRegulatorApproval = this.store.select(updateOrganisationAccountQuery.selectRequiresRegulatorApproval);
  panelTitle = computed(() =>
    this.requiresRegulatorApproval()
      ? SUBMIT_CONFIRMATION_CONTENT.regulatorApproval.title
      : SUBMIT_CONFIRMATION_CONTENT.noRegulatorApproval.title,
  );
  constructor(private readonly store: RequestTaskStore) {}
}
