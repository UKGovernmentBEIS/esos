import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, createUrlTreeFromSnapshot, Router, UrlTree } from '@angular/router';

import { Observable } from 'rxjs';

import { qualificationPhaseFromRouteData } from '@accounts/organisation-account-application/qualification-status-content-map';
import { RequestTaskStore } from '@common/request-task/+state';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state/update-organisation-account.selectors';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';

import { ORGANISATION_DETAILS_SUBTASK_PATH, OrganisationDetailsStepUrl } from './organisation-details.helper';

export const canActivateOrganisationDetailsFirstStep: CanActivateFn = (
  route: ActivatedRouteSnapshot,
): boolean | UrlTree | Observable<boolean> => {
  const store = inject(RequestTaskStore);
  const isCompleted = store.select(updateOrganisationAccountQuery.selectCanSubmit)();
  const previousUrl = inject(Router).currentNavigation()?.previousNavigation?.finalUrl?.toString() ?? '';
  const cameFromWithinSubtask = previousUrl.includes(`/${ORGANISATION_DETAILS_SUBTASK_PATH}/`);

  if (cameFromWithinSubtask) {
    return true;
  }

  if (isCompleted) {
    return createUrlTreeFromSnapshot(route, [OrganisationDetailsStepUrl.SUMMARY]);
  }

  return inject(UpdateOrganisationAccountService).resetFinalQualificationStatus();
};

export const canActivateOrganisationDetailsQualificationReason: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const routePhase = route.data.phase as 3 | 4;
  const phase = qualificationPhaseFromRouteData(routePhase);
  const updatedDetails = inject(RequestTaskStore).select(updateOrganisationAccountQuery.selectUpdatedDetails)();
  const qualified = updatedDetails?.qualificationStatuses?.find((entry) => entry.phase === phase)?.qualified;

  return (
    qualified === false ||
    createUrlTreeFromSnapshot(route, [
      `../${routePhase === 3 ? OrganisationDetailsStepUrl.QUALIFICATION_PHASE_3 : OrganisationDetailsStepUrl.QUALIFICATION_PHASE_4}`,
    ])
  );
};
