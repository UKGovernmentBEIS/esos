import { SideEffect } from '@common/forms/side-effects/side-effect';

import { UpdateOrganisationAccountTaskPayload } from '../../update-organisation-account.types';
import { ORGANISATION_DETAILS_SUBTASK_NAME } from './organisation-details.helper';

export class OrganisationDetailsSideEffect extends SideEffect {
  subtask = ORGANISATION_DETAILS_SUBTASK_NAME;

  apply<T extends UpdateOrganisationAccountTaskPayload>(currentPayload: T): T {
    const updatedDetails = currentPayload?.updatedDetails;

    if (!updatedDetails || updatedDetails.registrationNumber) {
      return currentPayload;
    }

    return {
      ...currentPayload,
      updatedDetails: { ...updatedDetails, registrationNumber: null },
    };
  }
}
