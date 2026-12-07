import { ChangeDetectionStrategy, Component, DestroyRef, inject } from '@angular/core';

import { requestTaskQuery, RequestTaskStore } from '@common/request-task/+state';
import { updateOrganisationAccountReviewQuery } from '@tasks/update-organisation-account-review/+state';
import { UpdateOrganisationAccountReviewSubmitDecisionService } from '@tasks/update-organisation-account-review/services';

import { UpdateOrganisationAccountReviewDecisionComponent } from '../decision';
import { OrganisationDetailsChangesComponent } from '../organisation-details-changes';

@Component({
  selector: 'esos-update-organisation-account-review',
  templateUrl: './update-organisation-account-review.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [UpdateOrganisationAccountReviewDecisionComponent, OrganisationDetailsChangesComponent],
})
export class UpdateOrganisationAccountReviewComponent {
  private readonly store = inject(RequestTaskStore);
  private readonly service = inject(UpdateOrganisationAccountReviewSubmitDecisionService);

  protected readonly changeRows = this.store.select(updateOrganisationAccountReviewQuery.selectChangeRows);
  protected readonly isEditable = this.store.select(requestTaskQuery.selectIsEditable);
  protected readonly submitError = this.service.submitError;

  constructor() {
    inject(DestroyRef).onDestroy(() => this.service.submitError.set(null));
  }
}
