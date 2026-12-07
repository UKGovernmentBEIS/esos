import { Routes } from '@angular/router';

import { QUALIFICATION_STATUS_CONTENT_MAP } from '@accounts/organisation-account-application/qualification-status-content-map';
import { ORGANISATION_DETAILS_SUBTASK_TITLE } from '@tasks/update-organisation-account/update-organisation-account-task-content';

import { DETAILS_CONTENT } from './details/details-content';
import { LOCATION_CONTENT } from './location/location-content';
import {
  canActivateOrganisationDetailsFirstStep,
  canActivateOrganisationDetailsQualificationReason,
} from './organisation-details.guard';
import { OrganisationDetailsStep, OrganisationDetailsStepUrl } from './organisation-details.helper';
import {
  organisationDetailsBacklinkResolver,
  registrationNumberBacklinkResolver,
  summaryBacklinkResolver,
} from './organisation-details-backlink.resolver';
import { invalidSicCodesResolver } from './organisation-details-invalid-sic-codes.resolver';
import { REGISTRATION_NUMBER_CONTENT } from './registration-number/registration-number-content';

export const ORGANISATION_DETAILS_ROUTES: Routes = [
  {
    path: OrganisationDetailsStepUrl.SUMMARY,
    title: ORGANISATION_DETAILS_SUBTASK_TITLE,
    data: { breadCrumb: false },
    resolve: { backlink: summaryBacklinkResolver },
    loadComponent: () => import('./summary').then((c) => c.SummaryComponent),
  },
  {
    path: '',
    canActivate: [canActivateOrganisationDetailsFirstStep],
    title: REGISTRATION_NUMBER_CONTENT.title,
    data: { breadCrumb: false },
    resolve: { backlink: registrationNumberBacklinkResolver },
    loadComponent: () => import('./registration-number').then((c) => c.RegistrationNumberComponent),
  },
  {
    path: OrganisationDetailsStep.DETAILS,
    title: DETAILS_CONTENT.headerCaption,
    data: { breadCrumb: false },
    resolve: {
      backlink: organisationDetailsBacklinkResolver(''),
      invalidSicCodes: invalidSicCodesResolver,
    },
    loadComponent: () => import('./details').then((c) => c.DetailsComponent),
  },
  {
    path: OrganisationDetailsStep.LOCATION,
    title: LOCATION_CONTENT.title,
    data: { breadCrumb: false },
    resolve: { backlink: organisationDetailsBacklinkResolver(OrganisationDetailsStep.DETAILS) },
    loadComponent: () => import('./location').then((c) => c.LocationComponent),
  },
  {
    path: OrganisationDetailsStep.QUALIFICATION_PHASE_3,
    title: QUALIFICATION_STATUS_CONTENT_MAP.PHASE_3.questionHeading,
    data: { breadCrumb: false, phase: 3 },
    resolve: { backlink: organisationDetailsBacklinkResolver(OrganisationDetailsStep.LOCATION) },
    loadComponent: () => import('./qualification').then((c) => c.QualificationComponent),
  },
  {
    path: OrganisationDetailsStep.QUALIFICATION_PHASE_3_REASON,
    canActivate: [canActivateOrganisationDetailsQualificationReason],
    title: QUALIFICATION_STATUS_CONTENT_MAP.PHASE_3.reasonHeading,
    data: { breadCrumb: false, phase: 3 },
    resolve: { backlink: organisationDetailsBacklinkResolver(OrganisationDetailsStep.QUALIFICATION_PHASE_3) },
    loadComponent: () => import('./qualification-reason').then((c) => c.QualificationReasonComponent),
  },
  {
    path: OrganisationDetailsStep.QUALIFICATION_PHASE_4,
    title: QUALIFICATION_STATUS_CONTENT_MAP.PHASE_4.questionHeading,
    data: { breadCrumb: false, phase: 4 },
    resolve: { backlink: organisationDetailsBacklinkResolver(OrganisationDetailsStep.QUALIFICATION_PHASE_3) },
    loadComponent: () => import('./qualification').then((c) => c.QualificationComponent),
  },
  {
    path: OrganisationDetailsStep.QUALIFICATION_PHASE_4_REASON,
    canActivate: [canActivateOrganisationDetailsQualificationReason],
    title: QUALIFICATION_STATUS_CONTENT_MAP.PHASE_4.reasonHeading,
    data: { breadCrumb: false, phase: 4 },
    resolve: { backlink: organisationDetailsBacklinkResolver(OrganisationDetailsStep.QUALIFICATION_PHASE_4) },
    loadComponent: () => import('./qualification-reason').then((c) => c.QualificationReasonComponent),
  },
];
