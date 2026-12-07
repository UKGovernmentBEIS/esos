import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';

import { ActivatedRouteStub } from '@testing';

import { NotificationErrorComponent } from './notification-errors.component';
import { NotificationErrorData } from './notification-errors.interfaces';

describe('NotificationErrorComponent', () => {
  let component: NotificationErrorComponent;
  let fixture: ComponentFixture<NotificationErrorComponent>;

  const data: NotificationErrorData = {
    code: 'NOC1001',
    message: 'Invalid NOC',
    data: [
      [
        {
          sectionName: 'uk.gov.esos.api.reporting.noc.phase3.domain.contactpersons.ContactPersons',
          message: 'Invalid section data',
          data: [['primaryContact.lastName - must not be blank']],
        },
      ],
    ],
  };

  class RouterStub {
    getCurrentNavigation() {
      return {
        extras: {
          state: { data },
        },
      };
    }
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        { provide: ActivatedRoute, useValue: new ActivatedRouteStub() },
        { provide: Router, useClass: RouterStub },
      ],
    });
    fixture = TestBed.createComponent(NotificationErrorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should return the submission not allowed error for NOC1002', () => {
    component.data = signal({
      code: 'NOC1002',
      message: 'Submission not allowed',
      data: [],
    } as NotificationErrorData);

    expect(component.errorList()).toEqual([
      {
        data: [['Submission not allowed.']],
        subtask: null,
        link: null,
      },
    ]);
  });

  it('should return the Phase 3 Qualification Flag error for NOC1003', () => {
    component.data = signal({
      code: 'NOC1003',
      message: 'Invalid Phase 3 Qualification Flag',
      data: [],
    } as NotificationErrorData);

    expect(component.errorList()).toEqual([
      {
        data: [
          [
            'The value of the Phase 3 Qualification Flag set at Organisation Account, does not match the one under section Reporting Obligation. Please update one of them so that they match.',
          ],
        ],
        subtask: null,
        link: null,
      },
    ]);
  });
});
