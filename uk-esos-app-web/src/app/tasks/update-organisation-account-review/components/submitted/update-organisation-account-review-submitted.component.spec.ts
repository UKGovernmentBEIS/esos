import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';

import { BreadcrumbService } from '@shared/breadcrumbs/breadcrumb.service';
import { ActivatedRouteStub, BasePage } from '@testing';

import { UpdateOrganisationAccountReviewSubmittedComponent } from './update-organisation-account-review-submitted.component';

describe('UpdateOrganisationAccountReviewSubmittedComponent', () => {
  let component: UpdateOrganisationAccountReviewSubmittedComponent;
  let fixture: ComponentFixture<UpdateOrganisationAccountReviewSubmittedComponent>;
  let page: Page;

  class Page extends BasePage<UpdateOrganisationAccountReviewSubmittedComponent> {
    get panel(): string {
      return this.query<HTMLDivElement>('govuk-panel').textContent.trim();
    }

    get dashboardLink(): HTMLAnchorElement {
      return this.query<HTMLAnchorElement>('a[routerLink="/dashboard"]');
    }
  }

  const createComponent = (isAccepted: string) => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [RouterTestingModule, UpdateOrganisationAccountReviewSubmittedComponent],
      providers: [{ provide: ActivatedRoute, useValue: new ActivatedRouteStub(undefined, { isAccepted }) }],
    });

    fixture = TestBed.createComponent(UpdateOrganisationAccountReviewSubmittedComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    fixture.detectChanges();
  };

  beforeEach(() => createComponent('true'));

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should confirm the approval when the query param is true', () => {
    expect(page.panel).toContain("You've approved the account details update");
  });

  it('should confirm the rejection when the query param is false', () => {
    createComponent('false');

    expect(page.panel).toContain("You've rejected the account details update");
  });

  it('should fall back to the rejection message when the query param is missing', () => {
    createComponent(undefined);

    expect(page.panel).toContain("You've rejected the account details update");
  });

  it('should explain what happens next', () => {
    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.textContent).toContain('What happens next');
    expect(compiled.textContent).toContain('An email will be sent to the relevant user with your decision');
  });

  it('should offer a way back to the dashboard', () => {
    expect(page.dashboardLink).toBeTruthy();
    expect(page.dashboardLink.textContent.trim()).toEqual('Return to dashboard');
  });

  it('should show the dashboard breadcrumb', () => {
    const breadcrumbs = TestBed.inject(BreadcrumbService);
    const spy = jest.spyOn(breadcrumbs, 'showDashboardBreadcrumb');

    component.ngOnInit();

    expect(spy).toHaveBeenCalled();
  });
});
