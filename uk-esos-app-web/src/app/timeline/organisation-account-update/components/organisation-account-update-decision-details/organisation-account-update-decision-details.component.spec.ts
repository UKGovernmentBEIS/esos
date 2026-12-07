import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { screen } from '@testing-library/angular';

import { OrganisationAccountUpdateDecisionPayload } from 'esos-api';

import { OrganisationAccountUpdateDecisionDetailsComponent } from './organisation-account-update-decision-details.component';

@Component({
  selector: 'esos-mock-parent',
  template: `<esos-organisation-account-update-decision-details [details]="details" />`,
  standalone: true,
  imports: [OrganisationAccountUpdateDecisionDetailsComponent],
})
class MockParentComponent {
  details: OrganisationAccountUpdateDecisionPayload = {
    decision: 'APPROVED',
    reason: 'TEST_REASON',
  };
}

describe('OrganisationAccountUpdateDecisionDetailsComponent', () => {
  let component: MockParentComponent;
  let fixture: ComponentFixture<MockParentComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [MockParentComponent],
    });

    fixture = TestBed.createComponent(MockParentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show approval details', () => {
    expect(screen.getByText('Approval details')).toBeVisible();
    expect(screen.getByText('Reason of approval')).toBeVisible();
    expect(screen.getByText('TEST_REASON')).toBeVisible();
  });

  it('should show rejection details', () => {
    component.details = {
      decision: 'REJECTED',
      reason: 'TEST_REJECTION_REASON',
    };
    fixture.detectChanges();

    expect(screen.getByText('Rejection details')).toBeVisible();
    expect(screen.getByText('Reason of rejection')).toBeVisible();
    expect(screen.getByText('TEST_REJECTION_REASON')).toBeVisible();
  });

  it('should recompute the decision action when the input changes', () => {
    expect(screen.getByText('Approval details')).toBeVisible();

    component.details = { ...component.details, decision: 'REJECTED' };
    fixture.detectChanges();

    expect(screen.queryByText('Approval details')).toBeNull();
    expect(screen.getByText('Rejection details')).toBeVisible();
  });
});
