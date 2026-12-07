import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormArray } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { of } from 'rxjs';

import { RequestTaskStore } from '@common/request-task/+state';
import { ORGANISATION_ACCOUNT_STATE_PROVIDER } from '@shared/providers/organisation-account.state.provider';
import { TaskItemStatus } from '@tasks/task-item-status';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state/update-organisation-account.selectors';
import { UpdateOrganisationAccountTaskStateProvider } from '@tasks/update-organisation-account/+state/update-organisation-account.state.provider';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { getStatusForSubtask } from '@tasks/update-organisation-account/update-organisation-account-task-content';
import { ActivatedRouteStub, MockType } from '@testing';

import { ReferenceDataService } from 'esos-api';

import { mockStateBuild } from '../../../testing/mock-data';
import { DetailsComponent } from './details.component';

describe('DetailsComponent', () => {
  let component: DetailsComponent;
  let fixture: ComponentFixture<DetailsComponent>;
  let store: RequestTaskStore;
  let activatedRoute: ActivatedRouteStub;

  const taskService: MockType<UpdateOrganisationAccountService> = {
    saveSubtask: jest.fn().mockImplementation(),
    get payload() {
      return store.select(updateOrganisationAccountQuery.selectPayload)();
    },
  };

  const referenceDataService: Partial<jest.Mocked<ReferenceDataService>> = {
    getInvalidSicCodes: jest.fn(),
  };

  beforeEach(() => {
    activatedRoute = new ActivatedRouteStub();
    referenceDataService.getInvalidSicCodes.mockReset().mockReturnValue(of([]));

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        RequestTaskStore,
        { provide: ORGANISATION_ACCOUNT_STATE_PROVIDER, useClass: UpdateOrganisationAccountTaskStateProvider },
        { provide: UpdateOrganisationAccountService, useValue: taskService },
        { provide: ReferenceDataService, useValue: referenceDataService },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild());

    fixture = TestBed.createComponent(DetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should prefill the form from the task payload', () => {
    expect(component.form.get('registeredName').value).toEqual('Mock organisation name');
    expect(component.form.get('addressDetails').value).toEqual(
      expect.objectContaining({ line1: 'Mock line 1', city: 'Mock city', postcode: 'AB1 2CD' }),
    );
  });

  describe('when the payload contains invalid SIC codes', () => {
    const createWithInvalidCodes = (invalidSicCodes: string[]) => {
      store.setState(mockStateBuild({ codes: ['01110', '99999', '01120'] }));
      activatedRoute.snapshot.data.invalidSicCodes = invalidSicCodes;
      fixture = TestBed.createComponent(DetailsComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();
    };

    it('should prefill only the valid codes', () => {
      createWithInvalidCodes(['99999']);

      expect(component.form.get('codes').value).toEqual(['01110', '01120']);
    });

    it('should leave one empty code input when all codes are invalid', () => {
      createWithInvalidCodes(['01110', '99999', '01120']);

      expect(component.form.get('codes').value).toEqual([null]);
    });
  });

  it('preserves the request competent authority so the details are complete', () => {
    taskService.saveSubtask.mockClear();
    store.setState(
      mockStateBuild({
        competentAuthority: undefined,
        qualificationStatuses: [
          { phase: 'PHASE_3', qualified: true },
          { phase: 'PHASE_4', qualified: true },
        ],
      }),
    );

    component.onSubmit();

    const payload = taskService.saveSubtask.mock.calls[0][0].payload;

    expect(payload.updatedDetails.competentAuthority).toBe('ENGLAND');
    expect(getStatusForSubtask(payload)).toBe(TaskItemStatus.COMPLETED);
  });

  it('should show errors on invalid SIC codes and not save', () => {
    taskService.saveSubtask.mockClear();
    const codes = component.form.get('codes') as FormArray;
    referenceDataService.getInvalidSicCodes.mockReturnValue(of([codes.at(0).value]));

    component.onSubmit();
    fixture.detectChanges();

    expect(referenceDataService.getInvalidSicCodes).toHaveBeenCalledWith(codes.value);
    expect(codes.at(0).hasError('invalidSicCode')).toBe(true);
    expect(fixture.nativeElement.querySelector('.govuk-error-summary').textContent).toContain('Enter a valid SIC code');
    expect(taskService.saveSubtask).not.toHaveBeenCalled();
  });
});
