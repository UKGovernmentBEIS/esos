import { ChangeDetectionStrategy, Component, Inject } from '@angular/core';
import { ReactiveFormsModule, UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { map } from 'rxjs';

import { PendingRequestService } from '@core/guards/pending-request.service';
import { OrganisationCompaniesHouseFormComponent } from '@shared/components/organisation-companies-house-form';
import { HouseCompanyDetailsService } from '@shared/services/house-company-details-service/house-company-details.service';
import { WizardStepComponent } from '@shared/wizard/wizard-step.component';
import { TASK_FORM } from '@tasks/task-form.token';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { UpdateOrganisationAccountTaskPayload } from '@tasks/update-organisation-account/update-organisation-account.types';
import { ORGANISATION_DETAILS_SUBTASK_TITLE } from '@tasks/update-organisation-account/update-organisation-account-task-content';
import produce from 'immer';

import { CompanyProfileDTO } from 'esos-api';

import { ORGANISATION_DETAILS_SUBTASK_NAME, OrganisationDetailsStep } from '../organisation-details.helper';
import { REGISTRATION_NUMBER_CONTENT } from './registration-number-content';
import { registrationNumberFormProvider } from './registration-number-form.provider';

@Component({
  selector: 'esos-update-organisation-account-registration-number',
  imports: [ReactiveFormsModule, WizardStepComponent, OrganisationCompaniesHouseFormComponent],
  templateUrl: './registration-number.component.html',
  providers: [registrationNumberFormProvider],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RegistrationNumberComponent {
  protected readonly heading = REGISTRATION_NUMBER_CONTENT.title;
  protected readonly caption = ORGANISATION_DETAILS_SUBTASK_TITLE;
  protected readonly submitText = REGISTRATION_NUMBER_CONTENT.submitText;

  constructor(
    @Inject(TASK_FORM) readonly form: UntypedFormGroup,
    readonly pendingRequest: PendingRequestService,
    private readonly service: UpdateOrganisationAccountService,
    private readonly route: ActivatedRoute,
    private readonly houseCompanyDetailsService: HouseCompanyDetailsService,
  ) {}

  onSubmit(): void {
    const isRegistered = this.form.get('registrationNumberExist').value;

    if (!isRegistered) {
      this.save(null, null);
      return;
    }

    const registrationNumber = this.form.get('registrationNumber').value;

    if (registrationNumber === this.service.payload.updatedDetails?.registrationNumber) {
      this.save(registrationNumber, null);
      return;
    }

    this.houseCompanyDetailsService
      .getCompanyProfile(registrationNumber)
      .pipe(
        map((companyProfile) => companyProfile),
        this.pendingRequest.trackRequest(),
      )
      .subscribe((companyProfile) => this.save(registrationNumber, companyProfile));
  }

  private save(registrationNumber: string, companyProfile: CompanyProfileDTO): void {
    this.service.saveSubtask({
      subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
      currentStep: OrganisationDetailsStep.REGISTRATION_NUMBER,
      route: this.route,
      payload: produce(this.service.payload, (payload: UpdateOrganisationAccountTaskPayload) => {
        payload.updatedDetails = {
          ...payload.updatedDetails,
          registrationNumber,
          otherTypeName: null,
          ...(companyProfile
            ? {
                name: companyProfile.name ?? payload.updatedDetails?.name,
                line1: companyProfile.address?.line1 ?? payload.updatedDetails?.line1,
                line2: companyProfile.address?.line2 ?? payload.updatedDetails?.line2,
                city: companyProfile.address?.city ?? payload.updatedDetails?.city,
                county: companyProfile.address?.county ?? payload.updatedDetails?.county,
                postcode: companyProfile.address?.postcode ?? payload.updatedDetails?.postcode,
                ...(companyProfile.sicCodes?.length
                  ? { type: 'SIC' as const, codes: companyProfile.sicCodes }
                  : undefined),
              }
            : undefined),
        };
      }),
    });
  }
}
