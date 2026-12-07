import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { ActivatedRouteStub } from '@testing';

import { mockStateBuild } from '../../testing/mock-data';
import { UpdateOrganisationAccountSubmissionTaskButtonsComponent } from './update-organisation-account-submission-task-buttons.component';

describe('UpdateOrganisationAccountSubmissionTaskButtonsComponent', () => {
  let component: UpdateOrganisationAccountSubmissionTaskButtonsComponent;
  let fixture: ComponentFixture<UpdateOrganisationAccountSubmissionTaskButtonsComponent>;
  let store: RequestTaskStore;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [RequestTaskStore, { provide: ActivatedRoute, useValue: new ActivatedRouteStub() }],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild());

    fixture = TestBed.createComponent(UpdateOrganisationAccountSubmissionTaskButtonsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
