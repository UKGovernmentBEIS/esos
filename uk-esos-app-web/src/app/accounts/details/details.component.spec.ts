import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';

import { firstValueFrom, of, Subject, throwError } from 'rxjs';

import { AuthService } from '@core/services/auth.service';
import { CountryService } from '@core/services/country.service';
import { AuthStore } from '@core/store/auth';
import { GovukDatePipe } from '@shared/pipes/govuk-date.pipe';
import { SharedModule } from '@shared/shared.module';
import { BasePage, CountryServiceStub } from '@testing';

import { RequestItemsService, RequestsService, UserStateDTO } from 'esos-api';

import { SharedUserModule } from '../../shared-user/shared-user.module';
import { AccountsStore } from '..';
import { mockedOrganisationAccountPayload } from '../testing/mock-data';
import { DetailsComponent, UPDATE_DAILY_LIMIT_ERROR, UPDATE_IN_PROGRESS_ERROR } from './details.component';

describe('DetailsComponent', () => {
  let component: DetailsComponent;
  let fixture: ComponentFixture<DetailsComponent>;
  let page: Page;
  let authStore: AuthStore;
  let accountsStore: AccountsStore;
  let authService: Partial<jest.Mocked<AuthService>>;

  class Page extends BasePage<DetailsComponent> {
    get heading() {
      return this.queryAll<HTMLHeadingElement>('h2');
    }

    get accountDetails() {
      return this.queryAll<HTMLElement>('dl dd:not(.govuk-summary-list__actions)');
    }

    get actions() {
      return this.queryAll<HTMLElement>('dl dd.govuk-summary-list__actions');
    }

    get updateButton() {
      return this.query<HTMLButtonElement>('button');
    }

    get updateNotice() {
      return this.query<HTMLElement>('.govuk-inset-text');
    }
  }

  let requestsService: { getRequestDetailsByAccountId: jest.Mock; processRequestCreateAction: jest.Mock };
  let requestItemsService: { getItemsByRequest: jest.Mock };

  const createModule = async () => {
    requestsService = {
      getRequestDetailsByAccountId: jest.fn().mockReturnValue(of({ total: 0 })),
      processRequestCreateAction: jest.fn().mockReturnValue(of({ requestId: 'request-1' })),
    };
    requestItemsService = { getItemsByRequest: jest.fn().mockReturnValue(of({ items: [] })) };

    await TestBed.configureTestingModule({
      imports: [RouterTestingModule, SharedModule, SharedUserModule, GovukDatePipe, DetailsComponent],
      providers: [
        AccountsStore,
        { provide: RequestsService, useValue: requestsService },
        { provide: RequestItemsService, useValue: requestItemsService },
        { provide: CountryService, useClass: CountryServiceStub },
        { provide: AuthService, useValue: authService },
      ],
    }).compileComponents();

    accountsStore = TestBed.inject(AccountsStore);
    accountsStore.setState({
      ...accountsStore.getState(),
      selectedAccount: { ...mockedOrganisationAccountPayload, id: 123, editable: true },
    });
    authStore = TestBed.inject(AuthStore);
  };

  const createComponent = () => {
    fixture = TestBed.createComponent(DetailsComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    fixture.detectChanges();
    jest.clearAllMocks();
  };

  beforeEach(async () => {
    authService = {
      loadUserState: jest.fn(),
    };
  });
  describe('account details for operators', () => {
    beforeEach(createModule);
    beforeEach(() => setUser('OPERATOR'));
    beforeEach(createComponent);

    it('should create', () => {
      expect(component).toBeTruthy();
    });

    it('should render the headings', () => {
      expect(page.heading.map((el) => el.textContent.trim())).toEqual(['Organisation details']);
    });

    it('should render the account details', () => {
      expect(page.accountDetails.map((dd) => dd.textContent.trim())).toEqual([
        'Yes',
        'Registration number',
        'Organisation name',
        'Classification type: Other Classification name: some classification name  Codes: CodeA, CodeB, CodeC',
        'Line 1',
        'City',
        'Aberdeenshire',
        'Post code',
        'England',
        'Yes, the organisation qualifies for ESOS and there is a notification outstanding',
        'No, the organisation does not qualify for ESOS',
        'Did not meet the requirement',
      ]);
    });

    it('should not render the edit links', () => {
      expect(Array.from(page.actions).filter((action) => action.textContent.trim() === 'Change').length).toEqual(0);
    });

    it('should render the update notice when the account is editable', () => {
      expect(page.updateNotice.textContent).toContain(
        " Select 'Update organisation details' to make any changes. Regulator approval is required for changes to the organisation’s: Companies House registration, company registration number (CRN), qualification status for the third or fourth compliance period. ",
      );
    });

    it('should start an organisation account update for the selected account', () => {
      const emitSpy = jest.spyOn(component.startUpdateError, 'emit');
      jest.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

      page.updateButton.click();

      expect(requestsService.getRequestDetailsByAccountId).toHaveBeenCalledWith({
        accountId: 123,
        category: 'PERMIT',
        requestTypes: ['ORGANISATION_ACCOUNT_UPDATE'],
        requestStatuses: ['IN_PROGRESS'],
        pageNumber: 0,
        pageSize: 1,
      });
      expect(emitSpy).toHaveBeenCalledWith(null);
      expect(requestsService.processRequestCreateAction).toHaveBeenCalledWith(
        {
          requestCreateActionType: 'ORGANISATION_ACCOUNT_UPDATE',
          requestCreateActionPayload: { payloadType: 'EMPTY_PAYLOAD' },
        },
        123,
      );
    });

    it('should ignore additional update attempts while checking for an existing update', () => {
      const response = new Subject<{ total: number }>();
      const requestItemsResponse = new Subject<{ items: [] }>();
      requestsService.getRequestDetailsByAccountId.mockReturnValue(response);
      requestItemsService.getItemsByRequest.mockReturnValue(requestItemsResponse);

      component.startUpdate(123);
      component.startUpdate(123);

      expect(requestsService.getRequestDetailsByAccountId).toHaveBeenCalledTimes(1);

      response.next({ total: 0 });

      expect(requestsService.processRequestCreateAction).toHaveBeenCalledTimes(1);
      component.startUpdate(123);
      expect(requestsService.getRequestDetailsByAccountId).toHaveBeenCalledTimes(1);

      requestItemsResponse.next({ items: [] });
      requestItemsResponse.complete();

      component.startUpdate(123);
      expect(requestsService.getRequestDetailsByAccountId).toHaveBeenCalledTimes(2);
    });

    it('should emit the in progress error and not start an update when one is already in progress', () => {
      requestsService.getRequestDetailsByAccountId.mockReturnValue(of({ total: 1 }));
      const emitSpy = jest.spyOn(component.startUpdateError, 'emit');

      page.updateButton.click();

      expect(emitSpy).toHaveBeenCalledWith(UPDATE_IN_PROGRESS_ERROR);
      expect(emitSpy).not.toHaveBeenCalledWith(null);
      expect(requestsService.processRequestCreateAction).not.toHaveBeenCalled();
    });

    it('should emit the daily limit error when the daily update limit has been reached', () => {
      requestsService.processRequestCreateAction.mockReturnValue(
        throwError(() => new HttpErrorResponse({ status: 400, error: { code: 'ACCOUNT1012' } })),
      );
      const emitSpy = jest.spyOn(component.startUpdateError, 'emit');
      const navigateSpy = jest.spyOn(TestBed.inject(Router), 'navigate');

      page.updateButton.click();

      expect(emitSpy).toHaveBeenLastCalledWith(UPDATE_DAILY_LIMIT_ERROR);
      expect(requestItemsService.getItemsByRequest).not.toHaveBeenCalled();
      expect(navigateSpy).not.toHaveBeenCalled();
    });

    it('should not render the update button when the account is not editable', () => {
      accountsStore.setState({
        ...accountsStore.getState(),
        selectedAccount: { ...mockedOrganisationAccountPayload, id: 123, editable: false },
      });
      fixture = TestBed.createComponent(DetailsComponent);
      page = new Page(fixture);
      fixture.detectChanges();

      expect(page.updateButton).toBeFalsy();
      expect(page.updateNotice).toBeFalsy();
    });

    it('should allow starting an account update when the selected account is editable', async () => {
      accountsStore.setState({
        ...accountsStore.getState(),
        selectedAccount: { ...mockedOrganisationAccountPayload, editable: true },
      });

      await expect(firstValueFrom(component.canStartUpdate$)).resolves.toBe(true);
    });

    it('should not allow starting an account update when the selected account is not editable', async () => {
      accountsStore.setState({
        ...accountsStore.getState(),
        selectedAccount: { ...mockedOrganisationAccountPayload, editable: false },
      });

      await expect(firstValueFrom(component.canStartUpdate$)).resolves.toBe(false);
    });
  });

  describe('account details for regulators', () => {
    beforeEach(createModule);
    beforeEach(() => setUser('REGULATOR'));
    beforeEach(createComponent);

    it('should create', () => {
      expect(component).toBeTruthy();
    });

    it('should render the headings', () => {
      expect(page.heading.map((el) => el.textContent.trim())).toEqual(['Organisation details']);
    });

    it('should render the account details', () => {
      expect(page.accountDetails.map((dd) => dd.textContent.trim())).toEqual([
        'Yes',
        'Registration number',
        'Organisation name',
        'Classification type: Other Classification name: some classification name  Codes: CodeA, CodeB, CodeC',
        'Line 1',
        'City',
        'Aberdeenshire',
        'Post code',
        'England',
        'Yes, the organisation qualifies for ESOS and there is a notification outstanding',
        'No, the organisation does not qualify for ESOS',
        'Did not meet the requirement',
      ]);
    });

    it('should not render the edit links', () => {
      expect(Array.from(page.actions).filter((action) => action.textContent.trim() === 'Change').length).toEqual(0);
    });
  });

  function setUser(role: UserStateDTO['roleType']) {
    authStore.setUserState({
      ...authStore.getState().userState,
      status: 'ENABLED',
      roleType: role,
      userId: role === 'REGULATOR' ? 'regUserId' : 'opTestId',
    });
  }
});
