import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterModule } from '@angular/router';

import { AccountNotesComponent, AccountsStore, OperatorsComponent, WorkflowsComponent } from '@accounts/index';
import { AuthService } from '@core/services/auth.service';
import { DestroySubject } from '@core/services/destroy-subject.service';
import { AuthStore } from '@core/store/auth';
import { PageHeadingComponent } from '@shared/page-heading/page-heading.component';
import { AccountStatusTagColorPipe } from '@shared/pipes/account-status-tag-color.pipe';
import { GovukDatePipe } from '@shared/pipes/govuk-date.pipe';
import { SharedModule } from '@shared/shared.module';
import { BasePage } from '@testing';

import { SharedUserModule } from '../shared-user/shared-user.module';
import { AccountComponent } from './account.component';
import { DetailsComponent } from './details/details.component';
import { mockedOrganisationAccount } from './testing/mock-data';

describe('AccountComponent', () => {
  let component: AccountComponent;
  let fixture: ComponentFixture<AccountComponent>;
  let authStore: AuthStore;
  let accountsStore: AccountsStore;
  let page: Page;
  let authService: Partial<jest.Mocked<AuthService>>;

  class Page extends BasePage<AccountComponent> {
    get heading() {
      return this.query<HTMLElement>('esos-page-heading h1.govuk-heading-xl');
    }

    get status() {
      return this.heading.querySelector<HTMLSpanElement>('govuk-tag');
    }

    get newTaskButton() {
      return this.query<HTMLButtonElement>('button[type="button"][routerLink="process-actions"]');
    }

    get tabs() {
      return Array.from(this.queryAll<HTMLLIElement>('ul.govuk-tabs__list > li'));
    }

    get startUpdateError() {
      return this.query<HTMLElement>('.govuk-error-summary');
    }
  }

  beforeEach(async () => {
    authService = {
      loadUserState: jest.fn(),
    };

    await TestBed.configureTestingModule({
      declarations: [AccountComponent, WorkflowsComponent, OperatorsComponent],
      imports: [
        RouterModule.forRoot([]),
        SharedModule,
        SharedUserModule,
        GovukDatePipe,
        PageHeadingComponent,
        DetailsComponent,
        AccountNotesComponent,
        AccountStatusTagColorPipe,
      ],
      providers: [AccountsStore, DestroySubject, { provide: AuthService, useValue: authService }],
    }).compileComponents();

    accountsStore = TestBed.inject(AccountsStore);
    accountsStore.setState({ ...accountsStore.getState(), selectedAccount: mockedOrganisationAccount });

    authStore = TestBed.inject(AuthStore);
    authStore.setUserState({
      ...authStore.getState().userState,
      status: 'ENABLED',
      roleType: 'OPERATOR',
      userId: 'opTestId',
    });
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AccountComponent);
    component = fixture.componentInstance;
    window.history.pushState({ accountTypes: 'ORGANISATION', page: '1' }, 'yes');
    page = new Page(fixture);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the account name', () => {
    expect(page.heading.textContent.trim()).toContain(mockedOrganisationAccount.name);
  });

  it('should render the details tab content by default', () => {
    expect(page.query('esos-account-details')).toBeTruthy();
    expect(page.query('esos-phases')).toBeFalsy();
  });

  it('should render the status', () => {
    expect(page.status.textContent.trim()).toEqual('LIVE');
  });

  it('should show and clear the start update error', () => {
    component.onStartUpdateError('There is already an account details update in progress');
    fixture.detectChanges();

    expect(page.startUpdateError.textContent).toContain('There is a problem');
    expect(page.startUpdateError.textContent).toContain('There is already an account details update in progress');

    component.onStartUpdateError('You have reached the maximum number of updates allowed per day. Try again tomorrow');
    fixture.detectChanges();

    expect(page.startUpdateError.textContent).toContain(
      'You have reached the maximum number of updates allowed per day. Try again tomorrow',
    );
    expect(page.startUpdateError.textContent).not.toContain('There is already an account details update in progress');

    component.onStartUpdateError(null);
    fixture.detectChanges();

    expect(page.startUpdateError).toBeFalsy();
  });

  describe('for operators', () => {
    beforeEach(() => {
      authStore.setUserState({
        ...authStore.getState().userState,
        roleType: 'OPERATOR',
        userId: 'opTestId',
      });
      fixture.detectChanges();
    });

    it('should render all tabs', () => {
      expect(page.tabs.map((tab) => tab.textContent.trim())).toEqual([
        'Details',
        'Phases',
        'Users and contacts',
        'Workflow history',
        'Notes',
      ]);
    });
  });

  describe('for verifiers', () => {
    beforeEach(() => {
      authStore.setUserState({
        ...authStore.getState().userState,
        roleType: 'VERIFIER',
        userId: 'verTestId',
      });
      fixture.detectChanges();
    });

    it('should not render the users and contacts tab', () => {
      expect(page.tabs.map((tab) => tab.textContent.trim())).toEqual([
        'Details',
        'Phases',
        'Workflow history',
        'Notes',
      ]);
    });

    it('should not render a button to start a new task', () => {
      expect(page.newTaskButton).toBeFalsy();
    });
  });

  describe('for regulators', () => {
    beforeEach(() => {
      authStore.setUserState({
        ...authStore.getState().userState,
        roleType: 'REGULATOR',
        userId: 'opTestId',
      });
      fixture.detectChanges();
    });

    it('should not render a button to start a new task', () => {
      expect(page.newTaskButton).toBeFalsy();
    });

    it('should render a button to start a new task if appropriate permissions are found', () => {
      authStore.setRegulatorPermissions({
        ...authStore.getState().regulatorPermissions,
        ACCOUNT_CLOSURE: 'EXECUTE',
      });
      fixture.detectChanges();

      expect(page.newTaskButton).toBeTruthy();
    });

    it('should render all tabs', () => {
      expect(page.tabs.map((tab) => tab.textContent.trim())).toEqual([
        'Details',
        'Phases',
        'Users and contacts',
        'Workflow history',
        'Notes',
      ]);
    });
  });
});
