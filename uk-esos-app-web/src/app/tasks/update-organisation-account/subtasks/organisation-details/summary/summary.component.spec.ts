import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { RequestTaskStore } from '@common/request-task/+state';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { ActivatedRouteStub, MockType } from '@testing';

import { mockStateBuild } from '../../../testing/mock-data';
import { SummaryComponent } from './summary.component';

describe('SummaryComponent', () => {
  let component: SummaryComponent;
  let fixture: ComponentFixture<SummaryComponent>;
  let store: RequestTaskStore;

  const activatedRoute = new ActivatedRouteStub();

  const taskService: MockType<UpdateOrganisationAccountService> = {
    submitSubtask: jest.fn().mockImplementation(),
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        RequestTaskStore,
        { provide: UpdateOrganisationAccountService, useValue: taskService },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild());

    fixture = TestBed.createComponent(SummaryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should expose the updated details from the task payload', () => {
    expect(component.updatedDetails()).toEqual(expect.objectContaining({ name: 'Mock organisation name' }));
  });

  it('should show the confirm button when the task is editable', () => {
    expect(fixture.nativeElement.querySelector('button')?.textContent.trim()).toBe('Confirm and complete');
  });

  it('should hide the confirm button when the task is not editable', () => {
    store.setState({ ...mockStateBuild(), isEditable: false });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('button')).toBeNull();
  });
});
