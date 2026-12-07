import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, Routes } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { of } from 'rxjs';

import { RequestTaskStore } from '@common/request-task/+state';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { MockType } from '@testing';
import produce from 'immer';

import { mockAnsweredQualificationStatuses, mockStateBuild } from '../../testing/mock-data';
import { UpdateOrganisationAccountTaskPayload } from '../../update-organisation-account.types';
import { canActivateOrganisationDetailsFirstStep } from './organisation-details.guard';

@Component({ template: '' })
class SummaryRouteComponent {}

@Component({ template: '' })
class RegistrationNumberRouteComponent {}

@Component({ template: '' })
class DetailsRouteComponent {}

const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'task/organisation-details' },
  {
    path: 'task/organisation-details',
    children: [
      {
        path: 'summary',
        component: SummaryRouteComponent,
      },
      {
        path: '',
        canActivate: [canActivateOrganisationDetailsFirstStep],
        component: RegistrationNumberRouteComponent,
      },
      { path: 'details', component: DetailsRouteComponent },
    ],
  },
];

describe('canActivateOrganisationDetailsFirstStep', () => {
  const taskService: MockType<UpdateOrganisationAccountService> = {
    resetFinalQualificationStatus: jest.fn().mockReturnValue(of(true)),
  };

  beforeEach(() => {
    taskService.resetFinalQualificationStatus.mockClear();

    TestBed.configureTestingModule({
      providers: [
        RequestTaskStore,
        provideRouter(routes),
        { provide: UpdateOrganisationAccountService, useValue: taskService },
      ],
    });
  });

  it('starts an incomplete subtask at the registration number step', async () => {
    const store = TestBed.inject(RequestTaskStore);
    const emptyDetailsState = produce(mockStateBuild(), (state) => {
      const payload = state.requestTaskItem.requestTask.payload as UpdateOrganisationAccountTaskPayload;
      payload.updatedDetails = undefined;
    });
    store.setState(emptyDetailsState);

    const harness = await RouterTestingHarness.create();
    const component = await harness.navigateByUrl('/task/organisation-details', RegistrationNumberRouteComponent);

    expect(TestBed.inject(Router).url).toBe('/task/organisation-details');
    expect(component).toBeInstanceOf(RegistrationNumberRouteComponent);
  });

  it('clears the last qualification answer when the wizard is restarted from outside the subtask', async () => {
    const store = TestBed.inject(RequestTaskStore);
    store.setState(
      mockStateBuild(
        { qualificationStatuses: [{ phase: 'PHASE_3', qualified: true }] },
        { name: 'Original organisation name' },
      ),
    );

    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/task/organisation-details', RegistrationNumberRouteComponent);

    expect(taskService.resetFinalQualificationStatus).toHaveBeenCalledTimes(1);
  });

  it('keeps the qualification answers when arriving from a summary change link', async () => {
    const store = TestBed.inject(RequestTaskStore);
    store.setState(
      mockStateBuild(
        { qualificationStatuses: mockAnsweredQualificationStatuses },
        { name: 'Original organisation name' },
      ),
    );

    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/task/organisation-details/summary', SummaryRouteComponent);
    const component = await harness.navigateByUrl('/task/organisation-details', RegistrationNumberRouteComponent);

    expect(TestBed.inject(Router).url).toBe('/task/organisation-details');
    expect(component).toBeInstanceOf(RegistrationNumberRouteComponent);
    expect(taskService.resetFinalQualificationStatus).not.toHaveBeenCalled();
  });

  it('redirects a completed subtask to its summary', async () => {
    const store = TestBed.inject(RequestTaskStore);
    store.setState(
      mockStateBuild(
        { qualificationStatuses: mockAnsweredQualificationStatuses },
        { name: 'Original organisation name' },
      ),
    );

    const harness = await RouterTestingHarness.create();
    const component = await harness.navigateByUrl('/task/organisation-details', SummaryRouteComponent);

    expect(TestBed.inject(Router).url).toBe('/task/organisation-details/summary');
    expect(component).toBeInstanceOf(SummaryRouteComponent);
    expect(taskService.resetFinalQualificationStatus).not.toHaveBeenCalled();
  });

  it('allows direct navigation to the summary', async () => {
    const store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild({ name: undefined }));

    const harness = await RouterTestingHarness.create();
    const component = await harness.navigateByUrl('/task/organisation-details/summary', SummaryRouteComponent);

    expect(TestBed.inject(Router).url).toBe('/task/organisation-details/summary');
    expect(component).toBeInstanceOf(SummaryRouteComponent);
  });
});
