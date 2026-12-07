import { ChangeDetectionStrategy, Component, DestroyRef, Inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormArray, UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { ORGANISATION_ACCOUNT_FORM } from '@accounts/core/organisation-account-form.token';
import { OrganisationAccountStore } from '@accounts/organisation-account-application/+state';
import { OrganisationDetailsComponent } from '@accounts/shared/organisation-details/organisation-details.component';
import { markInvalidSicCodes } from '@shared/components/activity-codes-input/activity-codes-input';
import { organisationDetailsFormProvider } from '@shared/components/organisation-details-form';

import { ReferenceDataService } from 'esos-api';

@Component({
  selector: 'esos-organisation-details-container',
  imports: [OrganisationDetailsComponent],
  templateUrl: './organisation-details-container.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [organisationDetailsFormProvider],
})
export class OrganisationDetailsContainerComponent {
  codeFormArray = this.form.get('codes') as FormArray;

  private readonly organisationDetails = viewChild(OrganisationDetailsComponent);

  constructor(
    @Inject(ORGANISATION_ACCOUNT_FORM) readonly form: UntypedFormGroup,
    private readonly organisationAccountStore: OrganisationAccountStore,
    private readonly referenceDataService: ReferenceDataService,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
    private readonly destroyRef: DestroyRef,
  ) {}

  submit(): void {
    const codes: string[] = this.codeFormArray.value;

    this.referenceDataService
      .getInvalidSicCodes(codes)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((invalidCodes) => {
        if (invalidCodes.length > 0) {
          markInvalidSicCodes(this.codeFormArray, invalidCodes);
          this.organisationDetails()?.showErrorSummary();
        } else {
          this.saveAndContinue();
        }
      });
  }

  private saveAndContinue(): void {
    if (this.form.dirty) {
      const registeredName = this.form.get('registeredName').value;
      const type = this.form.get('type').value;
      const codes = this.codeFormArray.value;
      const addressDetails = this.form.get('addressDetails').value;

      this.organisationAccountStore.setRegisteredName(registeredName);
      this.organisationAccountStore.setType(type);
      this.organisationAccountStore.setCodes(codes);
      this.organisationAccountStore.setAddress(addressDetails);

      this.router.navigate(['../location'], { relativeTo: this.route });
    } else {
      this.router.navigate(['../location'], { relativeTo: this.route });
    }
  }
}
