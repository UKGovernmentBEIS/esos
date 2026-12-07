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
import { QualificationReasonComponent } from './qualification-reason.component';

describe('QualificationReasonComponent', () => {
  let component: QualificationReasonComponent;
  let fixture: ComponentFixture<QualificationReasonComponent>;
  let store: RequestTaskStore;

  const activatedRoute = new ActivatedRouteStub(undefined, undefined, { phase: 3 });

  const taskService: MockType<UpdateOrganisationAccountService> = {
    saveSubtask: jest.fn(),
    get payload() {
      return store.select(updateOrganisationAccountQuery.selectPayload)();
    },
  };

  const createComponent = () => {
    fixture = TestBed.createComponent(QualificationReasonComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  beforeEach(() => {
    taskService.saveSubtask.mockClear();
    activatedRoute.snapshot.data.phase = 3;

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, QualificationReasonComponent],
      providers: [
        RequestTaskStore,
        { provide: ORGANISATION_ACCOUNT_STATE_PROVIDER, useClass: UpdateOrganisationAccountTaskStateProvider },
        { provide: UpdateOrganisationAccountService, useValue: taskService },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild());

    createComponent();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should update the phase 3 reason while preserving other qualification statuses', () => {
    store.setState(
      mockStateBuild({
        qualificationStatuses: [
          { phase: 'PHASE_3', qualified: false, reason: 'Previous phase 3 reason' },
          { phase: 'PHASE_4', qualified: false, reason: 'Phase 4 reason' },
        ],
      }),
    );
    const formGroup = new UntypedFormGroup({
      reason: new UntypedFormControl('Updated phase 3 reason'),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).toHaveBeenCalledWith(
      expect.objectContaining({
        subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
        currentStep: OrganisationDetailsStep.QUALIFICATION_PHASE_3_REASON,
        route: activatedRoute,
        payload: expect.objectContaining({
          updatedDetails: expect.objectContaining({
            qualificationStatuses: [
              { phase: 'PHASE_3', qualified: false, reason: 'Updated phase 3 reason' },
              { phase: 'PHASE_4', qualified: false, reason: 'Phase 4 reason' },
            ],
          }),
        }),
      }),
    );
  });

  it('should use the phase 4 reason step for phase 4', () => {
    store.setState(
      mockStateBuild({
        qualificationStatuses: [{ phase: 'PHASE_4', qualified: false, reason: 'Previous reason' }],
      }),
    );
    activatedRoute.snapshot.data.phase = 4;
    fixture.destroy();
    createComponent();
    const formGroup = new UntypedFormGroup({
      reason: new UntypedFormControl('Updated phase 4 reason'),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).toHaveBeenCalledWith(
      expect.objectContaining({
        currentStep: OrganisationDetailsStep.QUALIFICATION_PHASE_4_REASON,
        payload: expect.objectContaining({
          updatedDetails: expect.objectContaining({
            qualificationStatuses: [{ phase: 'PHASE_4', qualified: false, reason: 'Updated phase 4 reason' }],
          }),
        }),
      }),
    );
  });

  it('should not save when the form is invalid', () => {
    const formGroup = new UntypedFormGroup({
      reason: new UntypedFormControl(null, Validators.required),
    });

    component.onSubmit(formGroup);

    expect(taskService.saveSubtask).not.toHaveBeenCalled();
  });
});
