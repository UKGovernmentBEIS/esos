import { AbstractControl, UntypedFormBuilder } from '@angular/forms';

import { of } from 'rxjs';

import { RequestTaskStore } from '@common/request-task/+state';
import {
  companiesHouseNumberExists,
  registrationNumberNotExists,
} from '@shared/components/organisation-companies-house-form/organisation-companies-house-form.validators';
import { HouseCompanyDetailsService } from '@shared/services/house-company-details-service/house-company-details.service';
import { TASK_FORM } from '@tasks/task-form.token';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state/update-organisation-account.selectors';

import { GovukValidators } from 'govuk-components';

import { OrganisationAccountsService } from 'esos-api';

export const registrationNumberFormProvider = {
  provide: TASK_FORM,
  deps: [UntypedFormBuilder, RequestTaskStore, HouseCompanyDetailsService, OrganisationAccountsService],
  useFactory: (
    fb: UntypedFormBuilder,
    store: RequestTaskStore,
    houseCompanyDetailsService: HouseCompanyDetailsService,
    accountsService: OrganisationAccountsService,
  ) => {
    const payload = store.select(updateOrganisationAccountQuery.selectPayload)();
    const updatedDetails = payload?.updatedDetails;
    const originalRegistrationNumber = payload?.originalDetails?.registrationNumber;
    const registrationNumber = updatedDetails?.registrationNumber ?? '';
    const registrationNumberExist = updatedDetails ? !!updatedDetails.registrationNumber : null;

    const notExistsValidator = registrationNumberNotExists(accountsService);

    return fb.group({
      registrationNumberExist: [
        registrationNumberExist,
        GovukValidators.required('Select yes if the organisation is registered at Companies House'),
      ],
      registrationNumber: [
        { value: registrationNumber, disabled: registrationNumber === '' },
        [
          GovukValidators.required('Enter the registration number'),
          GovukValidators.pattern('^[a-zA-Z0-9]{8}$', 'The registration number must be 8 characters'),
          GovukValidators.minLength(
            8,
            'If your Company Registration Number has fewer than 8 numbers, add zeroes at the start',
          ),
        ],
        [
          (control: AbstractControl) =>
            control.value === originalRegistrationNumber ? of(null) : notExistsValidator(control),
          companiesHouseNumberExists(houseCompanyDetailsService),
        ],
      ],
    });
  },
};
