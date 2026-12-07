import { ChangeDetectionStrategy, Component } from '@angular/core';

import { DetailsComponent } from 'govuk-components';

@Component({
  selector: 'esos-about-noc-p4-description',
  imports: [DetailsComponent],
  templateUrl: './about-noc-p4-description.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AboutNocP4DescriptionComponent {}
