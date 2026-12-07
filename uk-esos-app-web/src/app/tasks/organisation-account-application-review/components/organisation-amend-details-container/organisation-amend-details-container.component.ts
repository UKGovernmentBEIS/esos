import { ChangeDetectionStrategy, Component, DestroyRef, Inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormArray, UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { ORGANISATION_ACCOUNT_FORM } from '@accounts/core/organisation-account-form.token';
import { PendingRequestService } from '@core/guards/pending-request.service';
import { markInvalidSicCodes } from '@shared/components/activity-codes-input/activity-codes-input';
import { ActivityCodesInputComponent } from '@shared/components/activity-codes-input/activity-codes-input.component';
import { SharedModule } from '@shared/shared.module';
import { WizardStepComponent } from '@shared/wizard/wizard-step.component';
import { OrganisationAccountApplicationReviewStateService } from '@tasks/organisation-account-application-review/+state/organisation-account-application-review-state.service';
import { OrganisationApplicationReviewAmendService } from '@tasks/organisation-account-application-review/services/organisation-application-review-amend.service';

import { ReferenceDataService } from 'esos-api';

import { organisationDetailsFormProvider } from 'src/app/shared/components/organisation-details-form';

@Component({
  selector: 'esos-organisation-amend-address-container',
  templateUrl: './organisation-amend-details-container.component.html',
  imports: [SharedModule, WizardStepComponent, ActivityCodesInputComponent],
  providers: [organisationDetailsFormProvider],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrganisationAmendDetailsContainerComponent {
  codeFormArray = this.form.get('codes') as FormArray;

  private readonly wizardStep = viewChild(WizardStepComponent);

  constructor(
    @Inject(ORGANISATION_ACCOUNT_FORM) readonly form: UntypedFormGroup,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly stateService: OrganisationAccountApplicationReviewStateService,
    private readonly amendService: OrganisationApplicationReviewAmendService,
    private readonly referenceDataService: ReferenceDataService,
    private readonly pendingRequest: PendingRequestService,
    private readonly destroyRef: DestroyRef,
  ) {}

  submit(): void {
    this.referenceDataService
      .getInvalidSicCodes(this.codeFormArray.value)
      .pipe(this.pendingRequest.trackRequest(), takeUntilDestroyed(this.destroyRef))
      .subscribe((invalidCodes) => {
        if (invalidCodes.length > 0) {
          markInvalidSicCodes(this.codeFormArray, invalidCodes);
          this.form.markAllAsTouched();
          this.wizardStep()?.isSummaryDisplayedSubject.next(true);
        } else {
          this.save();
        }
      });
  }

  private save(): void {
    if (this.form.dirty) {
      const registeredName = this.form.get('registeredName').value;
      const type = this.form.get('type').value;
      const codes = this.codeFormArray.value;
      const addressDetails = this.form.get('addressDetails').value;

      this.stateService.setRegisteredName(registeredName);
      this.stateService.setType(type);
      this.stateService.setOtherTypeName(null);
      this.stateService.setCodes(codes);
      this.stateService.setAddress(addressDetails);

      this.amendService.submitAmendRequest().subscribe({
        next: () => {
          this.router.navigate(['../../'], { relativeTo: this.route });
        },
      });
    } else {
      this.router.navigate(['../../'], { relativeTo: this.route });
    }
  }
}
