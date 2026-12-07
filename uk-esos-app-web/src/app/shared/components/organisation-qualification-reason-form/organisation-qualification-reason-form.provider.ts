import { UntypedFormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { ORGANISATION_ACCOUNT_FORM } from '@accounts/core/organisation-account-form.token';
import { qualificationPhaseFromRouteData } from '@accounts/organisation-account-application/qualification-status-content-map';
import {
  ORGANISATION_ACCOUNT_STATE_PROVIDER,
  OrganisationAccountStateProvider,
} from '@shared/providers/organisation-account.state.provider';

import { GovukValidators } from 'govuk-components';

export const organisationQualificationReasonFormProvider = {
  provide: ORGANISATION_ACCOUNT_FORM,
  deps: [UntypedFormBuilder, ORGANISATION_ACCOUNT_STATE_PROVIDER, ActivatedRoute],
  useFactory: (fb: UntypedFormBuilder, stateProvider: OrganisationAccountStateProvider, route: ActivatedRoute) => {
    const phase = qualificationPhaseFromRouteData(route.snapshot.data.phase);
    const reason = stateProvider.qualificationStatus?.find((entry) => entry.phase === phase)?.reason ?? null;

    return fb.group({
      reason: [
        reason,
        [
          GovukValidators.required('Enter the reason'),
          GovukValidators.maxLength(10000, 'Enter up to 10000 characters'),
        ],
      ],
    });
  },
};
