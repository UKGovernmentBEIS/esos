import { ChangeDetectionStrategy, Component, EventEmitter, Inject, Input, Output } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { ORGANISATION_ACCOUNT_FORM } from '@accounts/core/organisation-account-form.token';
import {
  QUALIFICATION_STATUS_CONTENT_MAP,
  qualificationPhaseFromRouteData,
} from '@accounts/organisation-account-application/qualification-status-content-map';
import { organisationWizardCancelLinkPath } from '@shared/constants/cancel-wizard-link-constants';
import { SharedModule } from '@shared/shared.module';
import { WizardStepComponent } from '@shared/wizard/wizard-step.component';

import { organisationQualificationQuestionFormProvider } from './organisation-qualification-question-form.provider';

@Component({
  selector: 'esos-organisation-qualification-question-form',
  templateUrl: './organisation-qualification-question-form.component.html',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [WizardStepComponent, SharedModule],
  providers: [organisationQualificationQuestionFormProvider],
})
export class OrganisationQualificationQuestionFormComponent {
  @Input() showCancelLink = true;
  @Input() headerCaption = 'Organisation details';
  @Input() showReturnLink = false;
  cancelLinkPath = organisationWizardCancelLinkPath;
  formGroup: UntypedFormGroup;
  content = QUALIFICATION_STATUS_CONTENT_MAP[qualificationPhaseFromRouteData(this.route.snapshot.data.phase)];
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
