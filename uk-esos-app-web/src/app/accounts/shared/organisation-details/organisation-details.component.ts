import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output, viewChild } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';

import { ActivityCodesGuidanceTemplateComponent } from '@shared/components/activity-codes-guidance-template/activity-codes-guidance-template.component';
import { ActivityCodesInputComponent } from '@shared/components/activity-codes-input/activity-codes-input.component';
import { organisationDetailsFormProvider } from '@shared/components/organisation-details-form';
import { SharedModule } from '@shared/shared.module';
import { WizardStepComponent } from '@shared/wizard/wizard-step.component';

@Component({
  selector: 'esos-organisation-details',
  templateUrl: './organisation-details.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [SharedModule, WizardStepComponent, ActivityCodesInputComponent, ActivityCodesGuidanceTemplateComponent],
  providers: [organisationDetailsFormProvider],
})
export class OrganisationDetailsComponent {
  @Input() headerCaption: string;
  @Input() form: UntypedFormGroup;
  @Input() showCancelLink: boolean = true;
  @Input() showReturnLink = false;
  @Output() readonly submitForm = new EventEmitter<UntypedFormGroup>();

  private readonly wizardStep = viewChild(WizardStepComponent);

  submit(): void {
    this.submitForm.emit(this.form);
  }

  showErrorSummary(): void {
    this.form.markAllAsTouched();
    this.wizardStep()?.isSummaryDisplayedSubject.next(true);
  }
}
