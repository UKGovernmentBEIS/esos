import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterModule } from '@angular/router';

import { of } from 'rxjs';

import { AuthStore } from '@core/store/auth';
import { SharedModule } from '@shared/shared.module';
import { BasePage } from '@testing';

import { RequestsService } from 'esos-api';

import { AccountsStore } from '..';
import { mockedOrganisationAccount } from '../testing/mock-data';
import { PhasesComponent } from './phases.component';

describe('PhasesComponent', () => {
  let component: PhasesComponent;
  let fixture: ComponentFixture<PhasesComponent>;
  let authStore: AuthStore;
  let accountsStore: AccountsStore;
  let page: Page;

  class Page extends BasePage<PhasesComponent> {
    get startTaskButton() {
      return this.query<HTMLButtonElement>('button[type="button"][routerLink="process-actions"]');
    }

    get noAvailableProcessesText() {
      return this.query<HTMLParagraphElement>('p.govuk-body');
    }

    get reportLinks() {
      return this.queryAll<HTMLAnchorElement>('a[govukLink]');
    }
  }

  beforeEach(async () => {
    const requestsServiceMock = {
      getRequestDetailsByAccountId: jest.fn().mockReturnValue(of({ requestDetails: [] })),
    };

    await TestBed.configureTestingModule({
      imports: [PhasesComponent, RouterModule.forRoot([]), SharedModule],
      providers: [AccountsStore, AuthStore, { provide: RequestsService, useValue: requestsServiceMock }],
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
    fixture = TestBed.createComponent(PhasesComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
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

    it('should render a button to start a new task', (done) => {
      component.showStartTask$.subscribe(() => {
        fixture.detectChanges();
        expect(page.startTaskButton).toBeTruthy();
        done();
      });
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

    it('should not render a button to start a new task', (done) => {
      component.showStartTask$.subscribe(() => {
        fixture.detectChanges();
        expect(page.startTaskButton).toBeFalsy();
        done();
      });
    });
  });

  describe('noAvailableProcesses$', () => {
    it('should emit true and render message when there are no reports', (done) => {
      component.noAvailableProcesses$.subscribe((value) => {
        fixture.detectChanges();
        expect(value).toBe(true);
        expect(page.noAvailableProcessesText.textContent).toContain('There are no available processes.');
        done();
      });
    });

    it('should emit false when reports exist even if no qualification status is qualified', (done) => {
      accountsStore.setState({
        ...accountsStore.getState(),
        selectedAccount: {
          ...mockedOrganisationAccount,
          qualificationStatuses: [
            { phase: 'PHASE_3', qualified: false, reason: 'reason1' },
            { phase: 'PHASE_4', qualified: false, reason: 'reason2' },
          ],
        },
      });

      (TestBed.inject(RequestsService).getRequestDetailsByAccountId as jest.Mock).mockReturnValue(
        of({
          requestDetails: [
            {
              id: '1',
              requestType: 'ENERGY_SAVINGS_REPORT',
              requestStatus: 'IN_PROGRESS',
              requestMetadata: { phase: '3' },
              creationDate: '2024-01-01',
            } as any,
          ],
        }),
      );

      fixture = TestBed.createComponent(PhasesComponent);
      component = fixture.componentInstance;
      page = new Page(fixture);
      fixture.detectChanges();

      component.noAvailableProcesses$.subscribe((value) => {
        fixture.detectChanges();
        expect(value).toBe(false);
        expect(page.noAvailableProcessesText).toBeFalsy();
        done();
      });
    });

    it('should emit false when reports exist and at least one qualification status is qualified', (done) => {
      (TestBed.inject(RequestsService).getRequestDetailsByAccountId as jest.Mock).mockReturnValue(
        of({
          requestDetails: [
            {
              id: '1',
              requestType: 'ENERGY_SAVINGS_REPORT',
              requestStatus: 'IN_PROGRESS',
              requestMetadata: { phase: '3' },
              creationDate: '2024-01-01',
            } as any,
          ],
        }),
      );

      fixture = TestBed.createComponent(PhasesComponent);
      component = fixture.componentInstance;
      page = new Page(fixture);
      fixture.detectChanges();

      component.noAvailableProcesses$.subscribe((value) => {
        fixture.detectChanges();
        expect(value).toBe(false);
        expect(page.noAvailableProcessesText).toBeFalsy();
        done();
      });
    });

    it('should emit true when qualificationStatuses is undefined and reports are empty', (done) => {
      accountsStore.setState({
        ...accountsStore.getState(),
        selectedAccount: { ...mockedOrganisationAccount, qualificationStatuses: undefined },
      });

      fixture = TestBed.createComponent(PhasesComponent);
      component = fixture.componentInstance;
      page = new Page(fixture);
      fixture.detectChanges();

      component.noAvailableProcesses$.subscribe((value) => {
        expect(value).toBe(true);
        done();
      });
    });

    it('should render the no available processes message when account status is DENIED', () => {
      accountsStore.setState({
        ...accountsStore.getState(),
        selectedAccount: {
          ...mockedOrganisationAccount,
          status: 'DENIED',
        },
      });

      (TestBed.inject(RequestsService).getRequestDetailsByAccountId as jest.Mock).mockReturnValue(
        of({
          requestDetails: [
            {
              id: '1',
              requestType: 'ENERGY_SAVINGS_REPORT',
              requestStatus: 'IN_PROGRESS',
              requestMetadata: { phase: 'PHASE_3' },
              creationDate: '2024-01-01',
            } as any,
          ],
        }),
      );

      fixture = TestBed.createComponent(PhasesComponent);
      component = fixture.componentInstance;
      page = new Page(fixture);
      fixture.detectChanges();

      expect(page.noAvailableProcessesText).toBeTruthy();
      expect(page.noAvailableProcessesText.textContent).toContain('There are no available processes.');
      expect(fixture.nativeElement.querySelector('.search-results-list_item')).toBeFalsy();
    });
  });

  it('should not render a link for reports with NOT_STARTED status', () => {
    (TestBed.inject(RequestsService).getRequestDetailsByAccountId as jest.Mock).mockReturnValue(
      of({
        requestDetails: [
          {
            id: '1',
            requestType: 'ENERGY_SAVINGS_REPORT',
            requestStatus: 'NOT_STARTED',
            requestMetadata: { phase: 'PHASE_3' },
            creationDate: '2024-01-01',
          } as any,
        ],
      }),
    );

    fixture = TestBed.createComponent(PhasesComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('.search-results-list_item')).toHaveLength(1);
    expect(page.reportLinks).toHaveLength(0);
  });
});
