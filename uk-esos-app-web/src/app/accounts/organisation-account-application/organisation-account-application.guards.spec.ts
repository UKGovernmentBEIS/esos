import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, Routes } from '@angular/router';

import { QualificationPhase } from '@shared/interfaces';

import { initialState, OrganisationAccountStore } from './+state';
import { canActivateQualificationReasonStep } from './organisation-account-application.guards';

function withQualified(phase: QualificationPhase, qualified: boolean | null) {
  return initialState.qualificationStatus.map((entry) => (entry.phase === phase ? { ...entry, qualified } : entry));
}

@Component({ template: '', standalone: true })
class StubComponent {}

const routes: Routes = [
  { path: 'phase-3', component: StubComponent },
  {
    path: 'phase-3-reason',
    component: StubComponent,
    data: { phase: 3 },
    canActivate: [canActivateQualificationReasonStep],
  },
  { path: 'phase-4', component: StubComponent },
  {
    path: 'phase-4-reason',
    component: StubComponent,
    data: { phase: 4 },
    canActivate: [canActivateQualificationReasonStep],
  },
];

describe('canActivateQualificationReasonStep', () => {
  let store: OrganisationAccountStore;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes)],
    });

    store = TestBed.inject(OrganisationAccountStore);
    router = TestBed.inject(Router);
  });

  it('allows phase-3-reason when phase3 was answered "No"', async () => {
    store.setState({ ...initialState, qualificationStatus: withQualified('PHASE_3', false) });
    await router.navigateByUrl('/phase-3-reason');
    expect(router.url).toBe('/phase-3-reason');
  });

  it('redirects away from phase-3-reason when phase3 was answered "Yes"', async () => {
    store.setState({ ...initialState, qualificationStatus: withQualified('PHASE_3', true) });
    await router.navigateByUrl('/phase-3-reason');
    expect(router.url).toBe('/phase-3');
  });

  it('redirects away from phase-3-reason when phase3 has not been answered yet', async () => {
    await router.navigateByUrl('/phase-3-reason');
    expect(router.url).toBe('/phase-3');
  });

  it('allows phase-4-reason when phase4 was answered "No"', async () => {
    store.setState({ ...initialState, qualificationStatus: withQualified('PHASE_4', false) });
    await router.navigateByUrl('/phase-4-reason');
    expect(router.url).toBe('/phase-4-reason');
  });

  it('redirects away from phase-4-reason when phase4 was answered "Yes"', async () => {
    store.setState({ ...initialState, qualificationStatus: withQualified('PHASE_4', true) });
    await router.navigateByUrl('/phase-4-reason');
    expect(router.url).toBe('/phase-4');
  });
});
