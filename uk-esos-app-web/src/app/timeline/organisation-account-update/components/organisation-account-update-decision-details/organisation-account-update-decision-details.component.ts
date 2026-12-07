import { LowerCasePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { SummaryHeaderComponent } from '@shared/summary-header/summary-header.component';

import {
  SummaryListComponent,
  SummaryListRowDirective,
  SummaryListRowKeyDirective,
  SummaryListRowValueDirective,
} from 'govuk-components';

import { OrganisationAccountUpdateDecisionPayload } from 'esos-api';

@Component({
  selector: 'esos-organisation-account-update-decision-details',
  imports: [
    LowerCasePipe,
    SummaryHeaderComponent,
    SummaryListComponent,
    SummaryListRowDirective,
    SummaryListRowKeyDirective,
    SummaryListRowValueDirective,
  ],
  templateUrl: './organisation-account-update-decision-details.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrganisationAccountUpdateDecisionDetailsComponent {
  readonly details = input.required<OrganisationAccountUpdateDecisionPayload>();

  protected readonly decisionAction = computed<'Approval' | 'Rejection'>(() =>
    this.details().decision === 'REJECTED' ? 'Rejection' : 'Approval',
  );
}
