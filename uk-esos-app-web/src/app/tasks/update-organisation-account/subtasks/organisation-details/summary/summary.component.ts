import { ChangeDetectionStrategy, Component } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { requestTaskQuery, RequestTaskStore } from '@common/request-task/+state';
import { ReturnToTaskOrActionPageComponent } from '@common/shared/components/return-to-link';
import { OrganisationAccountSummaryComponent } from '@shared/components/organisation-account-summary';
import { PageHeadingComponent } from '@shared/page-heading/page-heading.component';
import { PendingButtonDirective } from '@shared/pending-button.directive';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state/update-organisation-account.selectors';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { ORGANISATION_DETAILS_SUBTASK_TITLE } from '@tasks/update-organisation-account/update-organisation-account-task-content';

import { ButtonDirective } from 'govuk-components';

import {
  ORGANISATION_DETAILS_SUBTASK_NAME,
  OrganisationDetailsStep,
  OrganisationDetailsStepUrl,
} from '../organisation-details.helper';

@Component({
  selector: 'esos-update-organisation-account-summary',
  imports: [
    ButtonDirective,
    PageHeadingComponent,
    PendingButtonDirective,
    OrganisationAccountSummaryComponent,
    ReturnToTaskOrActionPageComponent,
  ],
  templateUrl: './summary.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SummaryComponent {
  protected readonly title = ORGANISATION_DETAILS_SUBTASK_TITLE;
  protected readonly stepUrls = OrganisationDetailsStepUrl;
  protected readonly linkPrefix = '..';

  updatedDetails = this.store.select(updateOrganisationAccountQuery.selectUpdatedDetails);
  isEditable = this.store.select(requestTaskQuery.selectIsEditable);

  constructor(
    private readonly service: UpdateOrganisationAccountService,
    private readonly store: RequestTaskStore,
    readonly route: ActivatedRoute,
  ) {}

  onSubmit(): void {
    this.service.submitSubtask({
      subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
      currentStep: OrganisationDetailsStep.SUMMARY,
      route: this.route,
      payload: this.service.payload,
    });
  }
}
