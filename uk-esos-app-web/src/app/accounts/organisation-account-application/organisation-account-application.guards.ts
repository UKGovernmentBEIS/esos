import { inject } from '@angular/core';
import { CanActivateFn, createUrlTreeFromSnapshot } from '@angular/router';

import { OrganisationAccountStore } from './+state';
import { qualificationPhaseFromRouteData } from './qualification-status-content-map';

export const canActivateQualificationReasonStep: CanActivateFn = (route) => {
  const routePhase = route.data.phase as 3 | 4;
  const phase = qualificationPhaseFromRouteData(routePhase);
  const qualificationStatus = inject(OrganisationAccountStore).state.qualificationStatus;
  const answer = qualificationStatus?.find((entry) => entry.phase === phase)?.qualified;
  return answer === false || createUrlTreeFromSnapshot(route, [routePhase === 3 ? '../phase-3' : '../phase-4']);
};
