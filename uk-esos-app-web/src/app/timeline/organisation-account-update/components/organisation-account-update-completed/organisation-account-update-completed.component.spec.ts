import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';

import { RequestActionStore } from '@common/request-action/+state';
import { screen } from '@testing-library/angular';

import { OrganisationAccountUpdateApplicationSubmittedRequestActionPayload } from 'esos-api';

import { OrganisationAccountUpdateCompletedComponent } from './organisation-account-update-completed.component';

describe('OrganisationAccountUpdateCompletedComponent', () => {
  let component: OrganisationAccountUpdateCompletedComponent;
  let fixture: ComponentFixture<OrganisationAccountUpdateCompletedComponent>;
  let store: RequestActionStore;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RouterTestingModule, OrganisationAccountUpdateCompletedComponent],
    });

    store = TestBed.inject(RequestActionStore);
    store.setAction({
      type: 'ORGANISATION_ACCOUNT_UPDATE_APPLICATION_SUBMITTED',
      payload: {
        payloadType: 'ORGANISATION_ACCOUNT_UPDATE_APPLICATION_SUBMITTED_PAYLOAD',
        updatedDetails: {
          registrationNumber: 'TEST_REG_NUM',
          name: 'TEST_NAME',
          competentAuthority: 'ENGLAND',
          line1: 'TEST_ADDRESS',
          city: 'TEST_CITY',
          county: 'TEST_COUNTY',
          postcode: 'TEST_PC',
        },
      } as OrganisationAccountUpdateApplicationSubmittedRequestActionPayload,
    });

    fixture = TestBed.createComponent(OrganisationAccountUpdateCompletedComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show the updated organisation details', () => {
    expect(screen.getByText('TEST_REG_NUM')).toBeVisible();
    expect(screen.getByText('TEST_NAME')).toBeVisible();
    expect(screen.getByText('England')).toBeVisible();
  });
});
