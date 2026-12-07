import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';

import { RequestTaskStore } from '@common/request-task/+state';
import { ActivatedRouteStub, BasePage } from '@testing';

import { OrganisationAccountPayload, RequestTaskItemDTO } from 'esos-api';

import { UpdateOrganisationAccountReviewSubmitDecisionService } from '../../services';
import { UpdateOrganisationAccountReviewComponent } from './update-organisation-account-review.component';

describe('UpdateOrganisationAccountReviewComponent', () => {
  let component: UpdateOrganisationAccountReviewComponent;
  let fixture: ComponentFixture<UpdateOrganisationAccountReviewComponent>;
  let store: RequestTaskStore;
  let page: Page;

  const originalDetails: OrganisationAccountPayload = {
    registrationNumber: 'TEST_REG_NUM',
    name: 'TEST_NAME',
    type: 'SIC',
    codes: ['01110'],
    line1: 'TEST_LINE_1',
    city: 'TEST_CITY',
    postcode: 'TEST_PC',
    competentAuthority: 'ENGLAND',
    qualificationStatuses: [{ phase: 'PHASE_3', qualified: true }],
  } as OrganisationAccountPayload;

  const updatedDetails: OrganisationAccountPayload = { ...originalDetails, name: 'TEST_NEW_NAME' };

  class Page extends BasePage<UpdateOrganisationAccountReviewComponent> {
    get changesTable(): HTMLTableElement {
      return this.query<HTMLTableElement>('table.esos-changes-table');
    }

    get decisionForm(): HTMLFormElement {
      return this.query<HTMLFormElement>('esos-update-organisation-account-review-decision form');
    }

    get highlightedCells(): HTMLTableCellElement[] {
      return this.queryAll<HTMLTableCellElement>('.esos-changes-table__cell--changed');
    }

    get errorSummary(): HTMLDivElement {
      return this.query<HTMLDivElement>('.govuk-error-summary');
    }
  }

  const createComponent = (isEditable: boolean) => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [RouterTestingModule, UpdateOrganisationAccountReviewComponent],
      providers: [{ provide: ActivatedRoute, useValue: new ActivatedRouteStub() }],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setIsEditable(isEditable);
    store.setRequestTaskItem({
      requestTask: {
        type: 'ORGANISATION_ACCOUNT_UPDATE_REVIEW',
        payload: {
          payloadType: 'ORGANISATION_ACCOUNT_UPDATE_REVIEW_PAYLOAD',
          originalDetails,
          updatedDetails,
        },
      },
    } as Partial<RequestTaskItemDTO>);

    fixture = TestBed.createComponent(UpdateOrganisationAccountReviewComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    fixture.detectChanges();
  };

  beforeEach(() => createComponent(true));

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the changes table built from the task payload', () => {
    expect(page.changesTable).toBeTruthy();
    expect(page.changesTable.textContent).toContain('TEST_NAME');
    expect(page.changesTable.textContent).toContain('TEST_NEW_NAME');
  });

  it('should highlight only the changed field', () => {
    expect(page.highlightedCells.length).toEqual(1);
    expect(page.highlightedCells[0].textContent).toContain('TEST_NEW_NAME');
  });

  it('should show the decision form when the task is editable', () => {
    expect(page.decisionForm).toBeTruthy();
  });

  it('should hide the decision form when the task is not editable', () => {
    createComponent(false);

    expect(page.changesTable).toBeTruthy();
    expect(page.decisionForm).toBeFalsy();
  });

  it('should never offer change links, as the review is read-only', () => {
    expect(page.queryAll<HTMLAnchorElement>('a').filter((link) => link.textContent.includes('Change'))).toEqual([]);
  });

  it('should not show the error summary when there is no submit error', () => {
    expect(page.errorSummary).toBeFalsy();
  });

  it('should show the error summary when the submit decision fails', () => {
    TestBed.inject(UpdateOrganisationAccountReviewSubmitDecisionService).submitError.set('TEST_ERROR_MESSAGE');
    fixture.detectChanges();

    expect(page.errorSummary).toBeTruthy();
    expect(page.errorSummary.textContent).toContain('There is a problem');
    expect(page.errorSummary.textContent).toContain('TEST_ERROR_MESSAGE');
  });

  it('should clear the submit error on destroy', () => {
    const service = TestBed.inject(UpdateOrganisationAccountReviewSubmitDecisionService);
    service.submitError.set('TEST_ERROR_MESSAGE');

    fixture.destroy();

    expect(service.submitError()).toBeNull();
  });
});
