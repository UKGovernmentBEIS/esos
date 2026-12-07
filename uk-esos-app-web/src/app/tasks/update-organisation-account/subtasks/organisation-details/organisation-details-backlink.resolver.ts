import { inject } from '@angular/core';
import { ResolveFn, Router } from '@angular/router';

import { OrganisationDetailsStepUrl } from './organisation-details.helper';

const previousUrl = (): string => {
  return inject(Router).currentNavigation()?.previousNavigation?.finalUrl?.toString() ?? '';
};

export const organisationDetailsBacklinkResolver =
  (previousStep: string): ResolveFn<string> =>
  () =>
    previousUrl().includes(OrganisationDetailsStepUrl.SUMMARY)
      ? `../${OrganisationDetailsStepUrl.SUMMARY}`
      : `../${previousStep}`;

export const registrationNumberBacklinkResolver: ResolveFn<string> = () =>
  previousUrl().includes(OrganisationDetailsStepUrl.SUMMARY) ? OrganisationDetailsStepUrl.SUMMARY : '../../';

export const summaryBacklinkResolver: ResolveFn<string> = () => {
  const previous = previousUrl();
  const cameFromWizardEnd =
    previous.includes(OrganisationDetailsStepUrl.QUALIFICATION_PHASE_4) ||
    previous.includes(OrganisationDetailsStepUrl.QUALIFICATION_PHASE_4_REASON);

  return cameFromWizardEnd ? `../${OrganisationDetailsStepUrl.QUALIFICATION_PHASE_4}` : '../../..';
};
