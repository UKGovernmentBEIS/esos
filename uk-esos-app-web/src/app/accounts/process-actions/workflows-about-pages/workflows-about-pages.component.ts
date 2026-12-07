import { ChangeDetectionStrategy, Component } from '@angular/core';

import { PageHeadingComponent } from '@shared/page-heading/page-heading.component';

import { AboutActionPlanP3DescriptionComponent } from '../about-action-plan-p3-description/about-action-plan-p3-description.component';
import { AboutNocP3DescriptionComponent } from '../about-noc-p3-description/about-noc-p3-description.component';
import { AboutProgressUpdate1P3DescriptionComponent } from '../about-progress-update-1-p3-description/about-progress-update-1-p3-description.component';
import { AboutProgressUpdate2P3DescriptionComponent } from '../about-progress-update-2-p3-description/about-progress-update-2-p3-description.component';

@Component({
  selector: 'esos-about-pages',
  imports: [
    AboutNocP3DescriptionComponent,
    AboutActionPlanP3DescriptionComponent,
    AboutProgressUpdate1P3DescriptionComponent,
    AboutProgressUpdate2P3DescriptionComponent,
    PageHeadingComponent,
  ],
  templateUrl: './workflows-about-pages.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WorkflowsAboutPagesComponent {}
