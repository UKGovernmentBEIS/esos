import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { QUALIFICATION_STATUS_CONTENT_MAP } from '@accounts/organisation-account-application/qualification-status-content-map';
import { QualificationPhase } from '@shared/interfaces';
import { ClassificationTypePipe } from '@shared/pipes/classification-type.pipe';
import { CompetentAuthorityLocationPipe } from '@shared/pipes/competent-authority-location.pipe';
import { SummaryHeaderComponent } from '@shared/summary-header/summary-header.component';

import { GovukComponentsModule } from 'govuk-components';

import { OrganisationAccountPayload, QualificationStatusDTO } from 'esos-api';

@Component({
  selector: 'esos-organisation-account-summary',
  templateUrl: './organisation-account-summary.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    GovukComponentsModule,
    RouterLink,
    SummaryHeaderComponent,
    CompetentAuthorityLocationPipe,
    ClassificationTypePipe,
  ],
})
export class OrganisationAccountSummaryComponent {
  constructor(readonly route: ActivatedRoute) {}

  protected readonly qualificationStatusContent = QUALIFICATION_STATUS_CONTENT_MAP;

  @Input() linkPrefix: string = 'organisation-account-application-review';
  @Input() organisation: OrganisationAccountPayload;
  @Input() isEditable = false;
  @Input() canChangeCA = true;
  @Input() canChangeRN = true;
  @Input() canChangeQualificationStatus = true;

  protected readonly qualificationPhases = Object.keys(QUALIFICATION_STATUS_CONTENT_MAP) as QualificationPhase[];

  protected qualificationStatusEntry(phase: QualificationPhase): QualificationStatusDTO | undefined {
    return this.organisation.qualificationStatuses?.find((entry) => entry.phase === phase);
  }

  protected phaseRouteSlug(phase: QualificationPhase): string {
    return phase.toLowerCase().replace('_', '-');
  }
}
