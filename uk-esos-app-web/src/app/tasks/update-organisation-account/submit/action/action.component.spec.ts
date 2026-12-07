import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { ActivatedRouteStub, BasePage, MockType } from '@testing';

import { mockStateBuild } from '../../testing/mock-data';
import { SUBMIT_ACTION_CONTENT, UpdateOrganisationAccountSubmitActionComponent } from './action.component';

describe('UpdateOrganisationAccountSubmitActionComponent', () => {
  let component: UpdateOrganisationAccountSubmitActionComponent;
  let fixture: ComponentFixture<UpdateOrganisationAccountSubmitActionComponent>;
  let store: RequestTaskStore;
  let page: Page;

  const activatedRoute = new ActivatedRouteStub();

  const taskService: MockType<UpdateOrganisationAccountService> = {
    submit: jest.fn().mockImplementation(),
    submitError: signal<string | null>(null) as any,
  };

  class Page extends BasePage<UpdateOrganisationAccountSubmitActionComponent> {
    get heading() {
      return this.query<HTMLHeadingElement>('h1')?.textContent.trim();
    }

    get body() {
      return this.query<HTMLParagraphElement>('p.govuk-body')?.textContent.trim();
    }

    get submitButton() {
      return this.query<HTMLButtonElement>('button[type="button"]');
    }

    get errorSummary() {
      return this.query<HTMLDivElement>('.govuk-error-summary');
    }
  }

  const createComponent = () => {
    fixture = TestBed.createComponent(UpdateOrganisationAccountSubmitActionComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    fixture.detectChanges();
  };

  beforeEach(() => {
    taskService.submitError.set(null);
    TestBed.configureTestingModule({
      providers: [
        RequestTaskStore,
        { provide: UpdateOrganisationAccountService, useValue: taskService },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
  });

  describe('when a change requires the regulator approval', () => {
    beforeEach(() => {
      store.setState(mockStateBuild({ registrationNumber: '87654321' }, { registrationNumber: '12345678' }));
      createComponent();
    });

    it('should create', () => {
      expect(component).toBeTruthy();
    });

    it('should display the submit to regulator content', () => {
      expect(page.heading).toEqual(SUBMIT_ACTION_CONTENT.regulatorApproval.title);
      expect(page.body).toEqual(SUBMIT_ACTION_CONTENT.regulatorApproval.body);
    });

    it('should submit and navigate to the confirmation page', () => {
      const taskServiceSpy = jest.spyOn(taskService, 'submit');

      page.submitButton.click();
      fixture.detectChanges();

      expect(taskServiceSpy).toHaveBeenCalledWith({
        subtask: 'submit',
        currentStep: 'action',
        route: activatedRoute,
      });
    });

    it('should not display the error summary by default', () => {
      expect(page.errorSummary).toBeNull();
    });

    it('should display the submit error when present', () => {
      taskService.submitError.set('An organisation account already exists with the same registration number');
      fixture.detectChanges();

      expect(page.errorSummary.textContent).toContain('There is a problem');
      expect(page.errorSummary.textContent).toContain(
        'An organisation account already exists with the same registration number',
      );
    });
  });

  describe('when no change requires the regulator approval', () => {
    beforeEach(() => {
      store.setState(
        mockStateBuild(
          { qualificationStatuses: [{ phase: 'PHASE_3', qualified: false, reason: 'Updated reason' }] },
          { qualificationStatuses: [{ phase: 'PHASE_3', qualified: false, reason: 'Original reason' }] },
        ),
      );
      createComponent();
    });

    it('should display the submit request content', () => {
      expect(page.heading).toEqual(SUBMIT_ACTION_CONTENT.noRegulatorApproval.title);
      expect(page.body).toEqual(SUBMIT_ACTION_CONTENT.noRegulatorApproval.body);
    });
  });
});
