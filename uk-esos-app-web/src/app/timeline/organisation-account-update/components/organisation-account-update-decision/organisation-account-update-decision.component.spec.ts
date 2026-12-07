import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';

import { RequestActionStore } from '@common/request-action/+state';
import { screen } from '@testing-library/angular';

import { OrganisationAccountUpdateDecisionSubmittedRequestActionPayload } from 'esos-api';

import { OrganisationAccountUpdateDecisionComponent } from './organisation-account-update-decision.component';

describe('OrganisationAccountUpdateDecisionComponent', () => {
  let component: OrganisationAccountUpdateDecisionComponent;
  let fixture: ComponentFixture<OrganisationAccountUpdateDecisionComponent>;
  let store: RequestActionStore;

  const payload = (decision: 'APPROVED' | 'REJECTED', reason: string) =>
    ({
      decision: {
        decision,
        reason,
      },
      updatedDetails: {
        registrationNumber: 'TEST_REG_NUM',
        name: 'TEST_NAME',
        competentAuthority: 'ENGLAND',
        line1: 'TEST_ADDRESS',
        city: 'TEST_CITY',
        county: 'TEST_COUNTY',
        postcode: 'TEST_PC',
      },
    }) as OrganisationAccountUpdateDecisionSubmittedRequestActionPayload;

  const createComponent = () => {
    fixture = TestBed.createComponent(OrganisationAccountUpdateDecisionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RouterTestingModule, OrganisationAccountUpdateDecisionComponent],
    });

    store = TestBed.inject(RequestActionStore);
    store.setAction({
      type: 'ORGANISATION_ACCOUNT_UPDATE_APPROVED',
      payload: payload('APPROVED', 'TEST_REASON'),
    });

    createComponent();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show the approval decision details', () => {
    expect(screen.getByText('Approval details')).toBeVisible();
    expect(screen.getByText('TEST_REASON')).toBeVisible();
  });

  it('should show the updated organisation details', () => {
    expect(screen.getByText('TEST_REG_NUM')).toBeVisible();
    expect(screen.getByText('TEST_NAME')).toBeVisible();
    expect(screen.getByText('England')).toBeVisible();
  });

  it('should not offer any change links', () => {
    expect(screen.queryAllByRole('link', { name: /Change/ })).toEqual([]);
  });

  it('should show the rejection decision details', () => {
    store.setAction({
      type: 'ORGANISATION_ACCOUNT_UPDATE_REJECTED',
      payload: payload('REJECTED', 'TEST_REJECTION_REASON'),
    });
    createComponent();

    expect(screen.getByText('Rejection details')).toBeVisible();
    expect(screen.getByText('TEST_REJECTION_REASON')).toBeVisible();
  });
});
