import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';

import { of } from 'rxjs';

import { ActivatedRouteStub, BasePage, MockType } from '@testing';

import { UpdateOrganisationAccountReviewSubmitDecisionService } from '../../services';
import { UPDATE_ORGANISATION_ACCOUNT_REVIEW_ROUTE_PATH } from '../../update-organisation-account-review-task-content';
import { UpdateOrganisationAccountReviewDecisionComponent } from './update-organisation-account-review-decision.component';

describe('UpdateOrganisationAccountReviewDecisionComponent', () => {
  let component: UpdateOrganisationAccountReviewDecisionComponent;
  let fixture: ComponentFixture<UpdateOrganisationAccountReviewDecisionComponent>;
  let page: Page;
  let router: Router;

  const activatedRoute = new ActivatedRouteStub();

  const service: MockType<UpdateOrganisationAccountReviewSubmitDecisionService> = {
    submitDecision: jest.fn().mockReturnValue(of(undefined)),
  };

  class Page extends BasePage<UpdateOrganisationAccountReviewDecisionComponent> {
    get radios(): HTMLInputElement[] {
      return this.queryAll<HTMLInputElement>('input[type="radio"]');
    }

    get approveRadio(): HTMLInputElement {
      return this.radios[0];
    }

    get rejectRadio(): HTMLInputElement {
      return this.radios[1];
    }

    get textareas(): HTMLTextAreaElement[] {
      return this.queryAll<HTMLTextAreaElement>('textarea');
    }

    get errorMessages(): string[] {
      return this.queryAll<HTMLElement>('.govuk-error-message').map((element) => element.textContent.trim());
    }

    get submitButton(): HTMLButtonElement {
      return this.query<HTMLButtonElement>('button[type="submit"]');
    }

    select(radio: HTMLInputElement): void {
      radio.click();
      this.fixture.detectChanges();
    }

    fill(textarea: HTMLTextAreaElement, value: string): void {
      textarea.value = value;
      textarea.dispatchEvent(new Event('input'));
      this.fixture.detectChanges();
    }
  }

  beforeEach(() => {
    jest.clearAllMocks();

    TestBed.configureTestingModule({
      imports: [RouterTestingModule, UpdateOrganisationAccountReviewDecisionComponent],
      providers: [
        { provide: UpdateOrganisationAccountReviewSubmitDecisionService, useValue: service },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    router = TestBed.inject(Router);
    jest.spyOn(router, 'navigate').mockResolvedValue(true);

    fixture = TestBed.createComponent(UpdateOrganisationAccountReviewDecisionComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render an approve and a reject option with no errors initially', () => {
    expect(page.radios.length).toEqual(2);
    expect(page.errorMessages).toEqual([]);
    expect(page.submitButton).toBeTruthy();
  });

  it('should not submit and should show an error when no decision is selected', () => {
    page.submitButton.click();
    fixture.detectChanges();

    expect(service.submitDecision).not.toHaveBeenCalled();
    expect(component.decisionForm.get('isAccepted').valid).toEqual(false);
    expect(page.errorMessages.join(' ')).toContain('You need to approve or reject the application');
  });

  it('should only require the reason belonging to the selected decision', () => {
    page.select(page.approveRadio);

    expect(component.decisionForm.get('acceptanceReason').enabled).toEqual(true);
    expect(component.decisionForm.get('rejectionReason').disabled).toEqual(true);

    page.submitButton.click();
    fixture.detectChanges();

    expect(service.submitDecision).not.toHaveBeenCalled();
    expect(page.errorMessages.join(' ')).toContain('Explain why you are approving this application');
    expect(page.errorMessages.join(' ')).not.toContain('Enter the reason for rejection');
  });

  it('should swap which reason is required when the decision changes', () => {
    page.select(page.rejectRadio);

    expect(component.decisionForm.get('rejectionReason').enabled).toEqual(true);
    expect(component.decisionForm.get('acceptanceReason').disabled).toEqual(true);
  });

  it('should submit an approval and navigate to the confirmation page', () => {
    page.select(page.approveRadio);
    page.fill(page.textareas[0], 'TEST_ACCEPTANCE_REASON');

    page.submitButton.click();
    fixture.detectChanges();

    expect(page.errorMessages).toEqual([]);
    expect(service.submitDecision).toHaveBeenCalledTimes(1);
    expect(service.submitDecision).toHaveBeenCalledWith(true, 'TEST_ACCEPTANCE_REASON');
    expect(router.navigate).toHaveBeenCalledWith([`${UPDATE_ORGANISATION_ACCOUNT_REVIEW_ROUTE_PATH}/submitted`], {
      relativeTo: activatedRoute,
      queryParams: { isAccepted: true },
    });
  });

  it('should submit a rejection and navigate to the confirmation page', () => {
    page.select(page.rejectRadio);
    page.fill(page.textareas[1], 'TEST_REJECTION_REASON');

    page.submitButton.click();
    fixture.detectChanges();

    expect(page.errorMessages).toEqual([]);
    expect(service.submitDecision).toHaveBeenCalledWith(false, 'TEST_REJECTION_REASON');
    expect(router.navigate).toHaveBeenCalledWith([`${UPDATE_ORGANISATION_ACCOUNT_REVIEW_ROUTE_PATH}/submitted`], {
      relativeTo: activatedRoute,
      queryParams: { isAccepted: false },
    });
  });
});
