import { ChangeDetectionStrategy, Component, EventEmitter, Inject, Input, Output } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { ORGANISATION_ACCOUNT_FORM } from '@accounts/core/organisation-account-form.token';
import {
  QUALIFICATION_STATUS_CONTENT_MAP,
  qualificationPhaseFromRouteData,
} from '@accounts/organisation-account-application/qualification-status-content-map';
import { organisationWizardCancelLinkPath } from '@shared/constants/cancel-wizard-link-constants';
import { SharedModule } from '@shared/shared.module';
import { WizardStepComponent } from '@shared/wizard/wizard-step.component';

import { organisationQualificationReasonFormProvider } from './organisation-qualification-reason-form.provider';

@Component({
  selector: 'esos-organisation-qualification-reason-form',
  templateUrl: './organisation-qualification-reason-form.component.html',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [WizardStepComponent, SharedModule, RouterLink],
  providers: [organisationQualificationReasonFormProvider],
})
export class OrganisationQualificationReasonFormComponent {
  @Input() showCancelLink = true;
  @Input() headerCaption = 'Organisation details';
  @Input() accountId?: number;
  @Input() showReturnLink = false;
  cancelLinkPath = organisationWizardCancelLinkPath;
  formGroup: UntypedFormGroup;
  phase = this.route.snapshot.data.phase as 3 | 4;
  content = QUALIFICATION_STATUS_CONTENT_MAP[qualificationPhaseFromRouteData(this.phase)];
  @Output() readonly submitForm = new EventEmitter<UntypedFormGroup>();

  constructor(
    @Inject(ORGANISATION_ACCOUNT_FORM) private readonly organisationForm: UntypedFormGroup,
    private readonly route: ActivatedRoute,
  ) {
    this.formGroup = this.organisationForm;
  }

  onSubmit(): void {
    if (this.formGroup.valid || this.formGroup.dirty) {
      this.submitForm.emit(this.formGroup);
    }
  }
}
