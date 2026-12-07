import { inject } from '@angular/core';
import { Router } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { notificationQuery } from '@tasks/notification/+state/notification.selectors';

import { isDecEnabled, isIso50001Enabled, WizardStep } from './alternative-compliance-routes.helper';

const getDecCertificatesBacklink = (complianceRouteDistribution: any): string => {
  return isIso50001Enabled(complianceRouteDistribution)
    ? `../${WizardStep.ISO_50001_CERTIFICATE_DETAILS}`
    : `../${WizardStep.ASSETS}`;
};

const getGdaCertificatesBacklink = (complianceRouteDistribution: any): string => {
  if (isDecEnabled(complianceRouteDistribution)) {
    return `../${WizardStep.DEC_CERTIFICATES_DETAILS}`;
  }
  if (isIso50001Enabled(complianceRouteDistribution)) {
    return `../${WizardStep.ISO_50001_CERTIFICATE_DETAILS}`;
  }
  return `../${WizardStep.ASSETS}`;
};

const getAssetsBacklink = (reportingObligationCategory: string): string => {
  return reportingObligationCategory !== 'ISO_50001_COVERING_ENERGY_USAGE'
    ? `../${WizardStep.ENERGY_CONSUMPTION_REDUCTION_CATEGORIES}`
    : `../${WizardStep.TOTAL_ENERGY_CONSUMPTION_REDUCTION}`;
};

export const alternativeComplianceRoutesBacklinkResolver = (currentStepRoute: string) => {
  return () => {
    const store = inject(RequestTaskStore);
    const router = inject(Router);

    const reportingObligationCategory = store.select(notificationQuery.selectReportingObligationCategory)();
    const complianceRouteDistribution = store.select(notificationQuery.selectReportingObligation)()
      .reportingObligationDetails.complianceRouteDistribution;
    const isChangeClicked = !!router.getCurrentNavigation().finalUrl.queryParams?.change;

    if (isChangeClicked) {
      return WizardStep.SUMMARY;
    }

    switch (currentStepRoute) {
      case WizardStep.ENERGY_CONSUMPTION_REDUCTION:
        return `../${WizardStep.TOTAL_ENERGY_CONSUMPTION_REDUCTION}`;

      case WizardStep.ENERGY_CONSUMPTION_REDUCTION_CATEGORIES:
        return `../${WizardStep.ENERGY_CONSUMPTION_REDUCTION}`;

      case WizardStep.ASSETS:
        return getAssetsBacklink(reportingObligationCategory);

      case WizardStep.ISO_50001_CERTIFICATE_DETAILS:
        return `../${WizardStep.ASSETS}`;

      case WizardStep.DEC_CERTIFICATES_DETAILS:
        return getDecCertificatesBacklink(complianceRouteDistribution);

      case WizardStep.GDA_CERTIFICATES_DETAILS:
        return getGdaCertificatesBacklink(complianceRouteDistribution);

      default:
        return WizardStep.SUMMARY;
    }
  };
};
