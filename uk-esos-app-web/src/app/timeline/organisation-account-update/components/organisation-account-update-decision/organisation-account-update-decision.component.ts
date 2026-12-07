import { ChangeDetectionStrategy, Component, inject } from '@angular/core';

import { RequestActionStore } from '@common/request-action/+state';
import { OrganisationAccountSummaryComponent } from '@shared/components/organisation-account-summary';
import { organisationAccountUpdateTimelineQuery } from '@timeline/organisation-account-update/+state';

import { OrganisationAccountUpdateDecisionDetailsComponent } from '../organisation-account-update-decision-details';

@Component({
  selector: 'esos-organisation-account-update-decision',
  templateUrl: './organisation-account-update-decision.component.html',
  imports: [OrganisationAccountSummaryComponent, OrganisationAccountUpdateDecisionDetailsComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrganisationAccountUpdateDecisionComponent {
  private readonly store = inject(RequestActionStore);

  protected readonly decision = this.store.select(organisationAccountUpdateTimelineQuery.selectDecision);
  protected readonly updatedDetails = this.store.select(organisationAccountUpdateTimelineQuery.selectUpdatedDetails);
}
