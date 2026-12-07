import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { ActivatedRouteStub } from '@testing';

import { mockStateBuild } from '../../testing/mock-data';
import {
  SUBMIT_CONFIRMATION_CONTENT,
  UpdateOrganisationAccountSubmitConfirmationComponent,
} from './confirmation.component';

describe('UpdateOrganisationAccountSubmitConfirmationComponent', () => {
  let component: UpdateOrganisationAccountSubmitConfirmationComponent;
  let fixture: ComponentFixture<UpdateOrganisationAccountSubmitConfirmationComponent>;
  let store: RequestTaskStore;

  const createComponent = () => {
    fixture = TestBed.createComponent(UpdateOrganisationAccountSubmitConfirmationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [RequestTaskStore, { provide: ActivatedRoute, useValue: new ActivatedRouteStub() }],
    });

    store = TestBed.inject(RequestTaskStore);
  });

  it('should create', () => {
    store.setState(mockStateBuild());
    createComponent();

    expect(component).toBeTruthy();
  });

  it('should display the sent to regulator title when the regulator approval is required', () => {
    store.setState(mockStateBuild({ registrationNumber: '87654321' }, { registrationNumber: '12345678' }));
    createComponent();

    expect(fixture.nativeElement.textContent).toContain(SUBMIT_CONFIRMATION_CONTENT.regulatorApproval.title);
  });

  it('should display the updated title when the regulator approval is not required', () => {
    store.setState(
      mockStateBuild(
        { qualificationStatuses: [{ phase: 'PHASE_3', qualified: false, reason: 'Updated reason' }] },
        { qualificationStatuses: [{ phase: 'PHASE_3', qualified: false, reason: 'Original reason' }] },
      ),
    );
    createComponent();

    expect(fixture.nativeElement.textContent).toContain(SUBMIT_CONFIRMATION_CONTENT.noRegulatorApproval.title);
  });
});
