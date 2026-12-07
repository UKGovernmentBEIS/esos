import { ChangeDetectionStrategy, Component } from '@angular/core';

import { DetailsComponent } from 'govuk-components';

@Component({
  selector: 'esos-about-action-plan-p4-description',
  imports: [DetailsComponent],
  templateUrl: './about-action-plan-p4-description.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AboutActionPlanP4DescriptionComponent {}
