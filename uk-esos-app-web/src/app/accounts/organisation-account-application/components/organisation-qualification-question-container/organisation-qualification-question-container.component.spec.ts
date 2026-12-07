import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';

import { ORGANISATION_ACCOUNT_STATE_PROVIDER } from '@shared/providers/organisation-account.state.provider';

import { mockCreateOrganisationAccountStateProvider } from '../../../testing/mock-create-organisation-account.state.provider';
import { mockCreateOrganisationAccountStore } from '../../../testing/mock-create-organisation-account.store';
import { initialState, OrganisationAccountStore } from '../../+state';
import { OrganisationQualificationQuestionContainerComponent } from './organisation-qualification-question-container.component';

describe('OrganisationQualificationQuestionContainerComponent', () => {
  let component: OrganisationQualificationQuestionContainerComponent;
  let fixture: ComponentFixture<OrganisationQualificationQuestionContainerComponent>;
  let router: Router;
  let navigateSpy: jest.SpyInstance;

  function setup(phase: 3 | 4) {
    mockCreateOrganisationAccountStore.upsertQualificationStatusEntry.mockClear();
    mockCreateOrganisationAccountStore._state.next(initialState);

    TestBed.configureTestingModule({
      imports: [RouterTestingModule, OrganisationQualificationQuestionContainerComponent],
      providers: [
        { provide: OrganisationAccountStore, useValue: mockCreateOrganisationAccountStore },
        { provide: ActivatedRoute, useValue: { snapshot: { data: { phase } } } },
        { provide: ORGANISATION_ACCOUNT_STATE_PROVIDER, useValue: mockCreateOrganisationAccountStateProvider },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(OrganisationQualificationQuestionContainerComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    navigateSpy = jest.spyOn(router, 'navigate');
    fixture.detectChanges();
  }

  it('should create', () => {
    setup(3);
    expect(component).toBeTruthy();
  });

  describe.each([3, 4] as const)('phase %d', (phase) => {
    const qualificationPhase = phase === 3 ? 'PHASE_3' : 'PHASE_4';

    beforeEach(() => setup(phase));

    it('should render the phase specific radio labels', () => {
      const labels = Array.from<HTMLLabelElement>(fixture.nativeElement.querySelectorAll('.govuk-radios__label')).map(
        (label) => label.textContent.trim(),
      );

      expect(labels).toEqual(
        phase === 3
          ? [
              'Yes, the organisation qualifies for ESOS and there is a notification outstanding',
              'No, the organisation did not qualify for ESOS',
            ]
          : [
              'Yes, the organisation qualifies for ESOS and will submit a notification',
              'No, the organisation does not qualify for ESOS',
            ],
      );
    });

    it('should not update store or navigate on an invalid form', () => {
      const mockFormGroup = { valid: false } as any;
      component.onSubmit(mockFormGroup);
      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).not.toHaveBeenCalled();
      expect(navigateSpy).not.toHaveBeenCalled();
    });

    it('should not update store but still navigate on a valid, pristine form', () => {
      const mockFormGroup = { valid: true, dirty: false } as any;
      component.onSubmit(mockFormGroup);
      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).not.toHaveBeenCalled();
      expect(navigateSpy).toHaveBeenCalledWith([phase === 3 ? '../phase-4' : '../summary'], expect.anything());
    });

    it('should update store and navigate to the reason step when answered "No"', () => {
      const mockFormGroup = {
        valid: true,
        dirty: true,
        get: jest.fn().mockReturnValue({ value: false }),
      } as any;
      component.onSubmit(mockFormGroup);
      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).toHaveBeenCalledWith(
        qualificationPhase,
        { qualified: false },
      );
      expect(navigateSpy).toHaveBeenCalledWith(
        [phase === 3 ? '../phase-3-reason' : '../phase-4-reason'],
        expect.anything(),
      );
    });

    it('should update store and skip the reason step when answered "Yes"', () => {
      const mockFormGroup = {
        valid: true,
        dirty: true,
        get: jest.fn().mockReturnValue({ value: true }),
      } as any;
      component.onSubmit(mockFormGroup);
      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).toHaveBeenCalledWith(
        qualificationPhase,
        { qualified: true, reason: null },
      );
      expect(navigateSpy).toHaveBeenCalledWith([phase === 3 ? '../phase-4' : '../summary'], expect.anything());
    });

    it('should clear a previously entered reason when the answer is changed to "Yes"', () => {
      mockCreateOrganisationAccountStore._state.next({
        ...mockCreateOrganisationAccountStore.state,
        qualificationStatus: mockCreateOrganisationAccountStore.state.qualificationStatus.map((entry) =>
          entry.phase === qualificationPhase ? { ...entry, reason: 'Some previously entered reason' } : entry,
        ),
      });

      const mockFormGroup = {
        valid: true,
        dirty: true,
        get: jest.fn().mockReturnValue({ value: true }),
      } as any;
      component.onSubmit(mockFormGroup);

      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).toHaveBeenCalledWith(
        qualificationPhase,
        { qualified: true, reason: null },
      );
      expect(
        mockCreateOrganisationAccountStore.state.qualificationStatus.find(
          (entry) => entry.phase === qualificationPhase,
        ).reason,
      ).toBeNull();
    });
  });
});
