import { inject } from '@angular/core';
import { ResolveFn } from '@angular/router';

import { of } from 'rxjs';

import { RequestTaskStore } from '@common/request-task/+state';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state/update-organisation-account.selectors';

import { ReferenceDataService } from 'esos-api';

export const invalidSicCodesResolver: ResolveFn<string[]> = () => {
  const referenceDataService = inject(ReferenceDataService);
  const details = inject(RequestTaskStore).select(updateOrganisationAccountQuery.selectUpdatedDetails)();
  const codes = details?.codes ?? [];

  if (details?.type === 'OTHER' || codes.length === 0) {
    return of([]);
  }

  return referenceDataService.getInvalidSicCodes(codes);
};
