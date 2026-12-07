import { ChangeDetectionStrategy, Component } from '@angular/core';

import { RequestActionStore } from '@common/request-action/+state';
import { OrganisationAccountSummaryComponent } from '@shared/components/organisation-account-summary';

import { organisationAccountUpdateTimelineQuery } from '../../+state/organisation-account-update.selectors';

@Component({
  selector: 'esos-organisation-account-update-completed',
  imports: [OrganisationAccountSummaryComponent],
  templateUrl: './organisation-account-update-completed.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrganisationAccountUpdateCompletedComponent {
  updatedDetails = this.store.select(organisationAccountUpdateTimelineQuery.selectUpdatedDetails);

  constructor(private readonly store: RequestActionStore) {}
}
