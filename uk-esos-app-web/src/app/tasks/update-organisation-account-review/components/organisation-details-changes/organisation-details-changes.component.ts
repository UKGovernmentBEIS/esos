import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { OrganisationDetailsChangeRow } from '@tasks/update-organisation-account-review/update-organisation-account-review-task-content';

@Component({
  selector: 'esos-organisation-details-changes',
  templateUrl: './organisation-details-changes.component.html',
  styleUrls: ['./organisation-details-changes.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrganisationDetailsChangesComponent {
  readonly heading = input('Organisation details');
  readonly rows = input<OrganisationDetailsChangeRow[]>([]);
}
