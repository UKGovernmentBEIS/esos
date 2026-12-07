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

import { mockStateBuild } from '../../../testing/mock-data';
import { ORGANISATION_DETAILS_SUBTASK_NAME, OrganisationDetailsStep } from '../organisation-details.helper';
import { QualificationComponent } from './qualification.component';

describe('QualificationComponent', () => {
  let component: QualificationComponent;
  let fixture: ComponentFixture<QualificationComponent>;
  let store: RequestTaskStore;

  const activatedRoute = new ActivatedRouteStub(undefined, undefined, { phase: 3 });

  const taskService: MockType<UpdateOrganisationAccountService> = {
    saveSubtask: jest.fn(),
    get payload() {
      return store.select(updateOrganisationAccountQuery.selectPayload)();
    },
  };

  beforeEach(() => {
    taskService.saveSubtask.mockClear();
    activatedRoute.snapshot.data.phase = 3;

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, QualificationComponent],
      providers: [
        RequestTaskStore,
        { provide: ORGANISATION_ACCOUNT_STATE_PROVIDER, useClass: UpdateOrganisationAccountTaskStateProvider },
        { provide: UpdateOrganisationAccountService, useValue: taskService },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild());

    fixture = TestBed.createComponent(QualificationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should add the phase 3 qualification status when the form is valid', () => {
    const formGroup = new UntypedFormGroup({
      answer: new UntypedFormControl(false),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).toHaveBeenCalledWith(
      expect.objectContaining({
        subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
        currentStep: OrganisationDetailsStep.QUALIFICATION_PHASE_3,
        route: activatedRoute,
        payload: expect.objectContaining({
          updatedDetails: expect.objectContaining({
            qualificationStatuses: [{ phase: 'PHASE_3', qualified: false, reason: undefined }],
          }),
        }),
      }),
    );
  });

  it('should preserve the reason and other phase statuses when updating a non-qualified answer', () => {
    const qualificationStatuses = [
      { phase: 'PHASE_3', qualified: false, reason: 'Existing reason' },
      { phase: 'PHASE_4', qualified: true },
    ] as const;
    store.setState(mockStateBuild({ qualificationStatuses: [...qualificationStatuses] }));
    const formGroup = new UntypedFormGroup({
      answer: new UntypedFormControl(false),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).toHaveBeenCalledWith(
      expect.objectContaining({
        payload: expect.objectContaining({
          updatedDetails: expect.objectContaining({
            qualificationStatuses: [
              { phase: 'PHASE_3', qualified: false, reason: 'Existing reason' },
              { phase: 'PHASE_4', qualified: true },
            ],
          }),
        }),
      }),
    );
  });

  it('should update the phase 4 status and clear its reason when the answer is qualified', () => {
    store.setState(
      mockStateBuild({
        qualificationStatuses: [
          { phase: 'PHASE_3', qualified: false, reason: 'Unchanged reason' },
          { phase: 'PHASE_4', qualified: false, reason: 'Previous reason' },
        ],
      }),
    );
    activatedRoute.snapshot.data.phase = 4;
    const formGroup = new UntypedFormGroup({
      answer: new UntypedFormControl(true),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).toHaveBeenCalledWith(
      expect.objectContaining({
        currentStep: OrganisationDetailsStep.QUALIFICATION_PHASE_4,
        payload: expect.objectContaining({
          updatedDetails: expect.objectContaining({
            qualificationStatuses: [
              { phase: 'PHASE_3', qualified: false, reason: 'Unchanged reason' },
              { phase: 'PHASE_4', qualified: true, reason: undefined },
            ],
          }),
        }),
      }),
    );
  });

  it('should not save when the form is invalid', () => {
    const formGroup = new UntypedFormGroup({
      answer: new UntypedFormControl(null, Validators.required),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).not.toHaveBeenCalled();
  });
});
