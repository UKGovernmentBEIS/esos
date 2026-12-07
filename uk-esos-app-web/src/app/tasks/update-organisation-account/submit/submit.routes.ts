import { inject } from '@angular/core';
import { Routes } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';

import { updateOrganisationAccountQuery } from '../+state';
import { SUBMIT_ACTION_CONTENT } from './action/action.component';

const resolveSubmitActionTitle = (): string =>
  inject(RequestTaskStore).select(updateOrganisationAccountQuery.selectRequiresRegulatorApproval)()
    ? SUBMIT_ACTION_CONTENT.regulatorApproval.title
    : SUBMIT_ACTION_CONTENT.noRegulatorApproval.title;

export const UPDATE_ORGANISATION_ACCOUNT_SUBMIT_ROUTES: Routes = [
  {
    path: '',
    children: [
      {
        path: '',
        title: resolveSubmitActionTitle,
        data: { breadcrumb: true, backlink: '../../' },
        loadComponent: () =>
          import('./action/action.component').then((c) => c.UpdateOrganisationAccountSubmitActionComponent),
      },
      {
        path: 'confirmation',
        loadComponent: () =>
          import('./confirmation/confirmation.component').then(
            (c) => c.UpdateOrganisationAccountSubmitConfirmationComponent,
          ),
      },
    ],
  },
];
