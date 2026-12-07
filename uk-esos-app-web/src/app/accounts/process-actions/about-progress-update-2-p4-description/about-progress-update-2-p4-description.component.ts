import { ChangeDetectionStrategy, Component } from '@angular/core';

import { DetailsComponent } from 'govuk-components';

@Component({
  selector: 'esos-about-progress-update-2-p4-description',
  imports: [DetailsComponent],
  templateUrl: './about-progress-update-2-p4-description.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AboutProgressUpdate2P4DescriptionComponent {}
