import { ChangeDetectionStrategy, Component, DestroyRef, Inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormArray, UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { ORGANISATION_ACCOUNT_FORM } from '@accounts/core/organisation-account-form.token';
import { OrganisationDetailsComponent } from '@accounts/shared/organisation-details/organisation-details.component';
import { requestTaskQuery, RequestTaskStore } from '@common/request-task/+state';
import { PendingRequestService } from '@core/guards/pending-request.service';
import {
  markInvalidSicCodes,
  removeInvalidSicCodes,
} from '@shared/components/activity-codes-input/activity-codes-input';
import { organisationDetailsFormProvider } from '@shared/components/organisation-details-form';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { UpdateOrganisationAccountTaskPayload } from '@tasks/update-organisation-account/update-organisation-account.types';
import produce from 'immer';

import { ReferenceDataService } from 'esos-api';

import { ORGANISATION_DETAILS_SUBTASK_NAME, OrganisationDetailsStep } from '../organisation-details.helper';
import { DETAILS_CONTENT } from './details-content';

@Component({
  selector: 'esos-update-organisation-account-details',
  imports: [OrganisationDetailsComponent],
  templateUrl: './details.component.html',
  providers: [organisationDetailsFormProvider],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DetailsComponent {
  protected readonly headerCaption = DETAILS_CONTENT.headerCaption;

  private readonly organisationDetails = viewChild(OrganisationDetailsComponent);

  constructor(
    @Inject(ORGANISATION_ACCOUNT_FORM) readonly form: UntypedFormGroup,
    private readonly service: UpdateOrganisationAccountService,
    private readonly referenceDataService: ReferenceDataService,
    private readonly pendingRequest: PendingRequestService,
    private readonly route: ActivatedRoute,
    private readonly store: RequestTaskStore,
    private readonly destroyRef: DestroyRef,
  ) {
    removeInvalidSicCodes(this.codeFormArray, this.route.snapshot.data.invalidSicCodes ?? []);
  }

  private get codeFormArray(): FormArray {
    return this.form.get('codes') as FormArray;
  }

  onSubmit(): void {
    this.referenceDataService
      .getInvalidSicCodes(this.codeFormArray.value)
      .pipe(this.pendingRequest.trackRequest(), takeUntilDestroyed(this.destroyRef))
      .subscribe((invalidCodes) => {
        if (invalidCodes.length > 0) {
          markInvalidSicCodes(this.codeFormArray, invalidCodes);
          this.organisationDetails()?.showErrorSummary();
        } else {
          this.save();
        }
      });
  }

  private save(): void {
    const type = this.form.get('type').value;
    const { line1, line2, city, county, postcode } = this.form.get('addressDetails').value;
    const competentAuthority =
      this.service.payload.updatedDetails?.competentAuthority ??
      this.store.select(requestTaskQuery.selectRequestInfo)()?.competentAuthority;

    if (!competentAuthority) {
      throw new Error('The request task does not include a competent authority');
    }

    this.service.saveSubtask({
      subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
      currentStep: OrganisationDetailsStep.DETAILS,
      route: this.route,
      payload: produce(this.service.payload, (payload: UpdateOrganisationAccountTaskPayload) => {
        payload.updatedDetails = {
          ...payload.updatedDetails,
          competentAuthority,
          name: this.form.get('registeredName').value,
          type,
          otherTypeName: null,
          codes: this.codeFormArray.value,
          line1,
          line2,
          city,
          county,
          postcode,
        };
      }),
    });
  }
}
