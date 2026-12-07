import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';

import { ORGANISATION_ACCOUNT_STATE_PROVIDER } from '@shared/providers/organisation-account.state.provider';

import { mockCreateOrganisationAccountStateProvider } from '../../../testing/mock-create-organisation-account.state.provider';
import { mockCreateOrganisationAccountStore } from '../../../testing/mock-create-organisation-account.store';
import { initialState, OrganisationAccountStore } from '../../+state';
import { OrganisationQualificationReasonContainerComponent } from './organisation-qualification-reason-container.component';

describe('OrganisationQualificationReasonContainerComponent', () => {
  let component: OrganisationQualificationReasonContainerComponent;
  let fixture: ComponentFixture<OrganisationQualificationReasonContainerComponent>;
  let router: Router;
  let navigateSpy: jest.SpyInstance;

  function setup(phase: 3 | 4) {
    mockCreateOrganisationAccountStore.upsertQualificationStatusEntry.mockClear();
    mockCreateOrganisationAccountStore._state.next(initialState);

    TestBed.configureTestingModule({
      imports: [RouterTestingModule, OrganisationQualificationReasonContainerComponent],
      providers: [
        { provide: OrganisationAccountStore, useValue: mockCreateOrganisationAccountStore },
        { provide: ActivatedRoute, useValue: { snapshot: { data: { phase } } } },
        { provide: ORGANISATION_ACCOUNT_STATE_PROVIDER, useValue: mockCreateOrganisationAccountStateProvider },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(OrganisationQualificationReasonContainerComponent);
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

    it('should not update store or navigate on an invalid form', () => {
      const mockFormGroup = { valid: false } as any;
      component.onSubmit(mockFormGroup);
      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).not.toHaveBeenCalled();
      expect(navigateSpy).not.toHaveBeenCalled();
    });

    it('should not update store but still navigate onward on a valid, pristine form', () => {
      const mockFormGroup = { valid: true, dirty: false } as any;
      component.onSubmit(mockFormGroup);
      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).not.toHaveBeenCalled();
      expect(navigateSpy).toHaveBeenCalledWith([phase === 3 ? '../phase-4' : '../summary'], expect.anything());
    });

    it('should update store with the reason and navigate onward on a valid, dirty form', () => {
      const mockFormGroup = {
        valid: true,
        dirty: true,
        get: jest.fn().mockReturnValue({ value: 'Some reason' }),
      } as any;
      component.onSubmit(mockFormGroup);
      expect(mockCreateOrganisationAccountStore.upsertQualificationStatusEntry).toHaveBeenCalledWith(
        qualificationPhase,
        { reason: 'Some reason' },
      );
      expect(navigateSpy).toHaveBeenCalledWith([phase === 3 ? '../phase-4' : '../summary'], expect.anything());
    });
  });
});
