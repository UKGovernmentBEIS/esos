import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { UntypedFormControl, UntypedFormGroup, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { ORGANISATION_ACCOUNT_STATE_PROVIDER } from '@shared/providers/organisation-account.state.provider';
import { updateOrganisationAccountQuery } from '@tasks/update-organisation-account/+state/update-organisation-account.selectors';
import { UpdateOrganisationAccountTaskStateProvider } from '@tasks/update-organisation-account/+state/update-organisation-account.state.provider';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { ActivatedRouteStub, MockType } from '@testing';

import { mockStateBuild, mockUpdatedDetails } from '../../../testing/mock-data';
import { ORGANISATION_DETAILS_SUBTASK_NAME, OrganisationDetailsStep } from '../organisation-details.helper';
import { LocationComponent } from './location.component';

describe('LocationComponent', () => {
  let component: LocationComponent;
  let fixture: ComponentFixture<LocationComponent>;
  let store: RequestTaskStore;

  const activatedRoute = new ActivatedRouteStub();

  const taskService: MockType<UpdateOrganisationAccountService> = {
    saveSubtask: jest.fn(),
    get payload() {
      return store.select(updateOrganisationAccountQuery.selectPayload)();
    },
  };

  beforeEach(() => {
    taskService.saveSubtask.mockClear();

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, LocationComponent],
      providers: [
        RequestTaskStore,
        { provide: ORGANISATION_ACCOUNT_STATE_PROVIDER, useClass: UpdateOrganisationAccountTaskStateProvider },
        { provide: UpdateOrganisationAccountService, useValue: taskService },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild());

    fixture = TestBed.createComponent(LocationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should save the selected competent authority when the form is valid', () => {
    const formGroup = new UntypedFormGroup({
      location: new UntypedFormControl('SCOTLAND'),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).toHaveBeenCalledWith(
      expect.objectContaining({
        subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
        currentStep: OrganisationDetailsStep.LOCATION,
        route: activatedRoute,
        payload: expect.objectContaining({
          updatedDetails: {
            ...mockUpdatedDetails,
            competentAuthority: 'SCOTLAND',
          },
        }),
      }),
    );
  });

  it('should not save when the form is invalid', () => {
    const formGroup = new UntypedFormGroup({
      location: new UntypedFormControl(null, Validators.required),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).not.toHaveBeenCalled();
  });
});
