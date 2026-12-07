import { Routes } from '@angular/router';

import { SideEffectsHandler } from '@common/forms/side-effects';

import { ORGANISATION_DETAILS_SUBTASK_PATH } from './subtasks/organisation-details/organisation-details.helper';
import {
  provideUpdateOrganisationAccountSideEffects,
  provideUpdateOrganisationAccountStepFlowManagers,
  provideUpdateOrganisationAccountTaskServices,
} from './update-organisation-account.providers';

export const UPDATE_ORGANISATION_ACCOUNT_ROUTES: Routes = [
  {
    path: '',
    providers: [
      SideEffectsHandler,
      provideUpdateOrganisationAccountTaskServices(),
      provideUpdateOrganisationAccountSideEffects(),
      provideUpdateOrganisationAccountStepFlowManagers(),
    ],
    children: [
      {
        path: ORGANISATION_DETAILS_SUBTASK_PATH,
        loadChildren: () => import('./subtasks/organisation-details').then((r) => r.ORGANISATION_DETAILS_ROUTES),
      },
      {
        path: 'submit',
        loadChildren: () => import('./submit').then((r) => r.UPDATE_ORGANISATION_ACCOUNT_SUBMIT_ROUTES),
      },
    ],
  },
];
