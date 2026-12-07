import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';

import { GovukValidators } from '../error-message';
import { SelectComponent } from './select.component';

describe('SelectComponent', () => {
  @Component({
    standalone: true,
    imports: [SelectComponent, ReactiveFormsModule],
    template: `
      <div
        govuk-select
        [options]="[
          { text: 'First', value: 1 },
          { text: 'Second', value: 2 },
        ]"
        [formControl]="control"
      >
        <option [ngValue]="3">Third</option>
      </div>
    `,
  })
  class TestComponent {
    control = new FormControl();
  }

  let component: SelectComponent;
  let hostComponent: TestComponent;
  let fixture: ComponentFixture<TestComponent>;
  let element: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReactiveFormsModule],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TestComponent);
    hostComponent = fixture.componentInstance;
    component = fixture.debugElement.query(By.directive(SelectComponent)).componentInstance;
    element = fixture.nativeElement;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the options', () => {
    const options = element.querySelectorAll('option');
    expect(options).toHaveLength(3);
    expect(options[0].textContent.trim()).toEqual('First');
    expect(options[1].textContent.trim()).toEqual('Second');
    expect(options[2].textContent.trim()).toEqual('Third');
  });

  it('should disable the select', () => {
    hostComponent.control.disable();
    fixture.detectChanges();

    const select = element.querySelector<HTMLSelectElement>('select');

    expect(select.disabled).toBeTruthy();
  });

  it('should assign value', () => {
    hostComponent.control.patchValue(1);
    fixture.detectChanges();

    const select = element.querySelector<HTMLSelectElement>('select');
    expect(select.value).toEqual('0: 1');
  });

  it('emit value', () => {
    const select = element.querySelector<HTMLSelectElement>('select');
    select.value = select.options[0].value;
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    expect(hostComponent.control.value).toEqual(1);
  });
});

describe('SelectComponent errors', () => {
  @Component({
    standalone: true,
    imports: [SelectComponent, ReactiveFormsModule],
    template: `
      <form [formGroup]="form">
        <div govuk-select label="User" formControlName="user" [options]="[{ text: 'First', value: 1 }]"></div>
        <button type="submit">Submit</button>
      </form>
    `,
  })
  class TestComponent {
    form: FormGroup;
  }

  const submitEmpty = (updateOn: 'submit' | 'change'): ComponentFixture<TestComponent> => {
    const fixture = TestBed.createComponent(TestComponent);
    fixture.componentInstance.form = new FormGroup(
      { user: new FormControl(null, GovukValidators.required('Select a user')) },
      { updateOn },
    );
    fixture.detectChanges();

    fixture.nativeElement.querySelector('button').click();
    fixture.detectChanges();

    return fixture;
  };

  it.each(['submit', 'change'] as const)('should show a single error once submitted (updateOn: %s)', (updateOn) => {
    const element: HTMLElement = submitEmpty(updateOn).nativeElement;
    const errors = element.querySelectorAll('.govuk-error-message');

    expect(errors).toHaveLength(1);
    expect(errors[0].textContent).toContain('Select a user');
    expect(element.querySelector('select').classList).toContain('govuk-select--error');
    expect(element.querySelector('div[govuk-select]').classList).toContain('govuk-form-group--error');
  });

  it.each(['submit', 'change'] as const)(
    'should clear the error once a value is selected and submitted (updateOn: %s)',
    (updateOn) => {
      const fixture = submitEmpty(updateOn);
      const element: HTMLElement = fixture.nativeElement;
      const select = element.querySelector('select');

      select.value = select.options[0].value;
      select.dispatchEvent(new Event('change'));
      element.querySelector('button').click();
      fixture.detectChanges();

      expect(fixture.componentInstance.form.value).toEqual({ user: 1 });
      expect(element.querySelectorAll('.govuk-error-message')).toHaveLength(0);
      expect(select.classList).not.toContain('govuk-select--error');
      expect(element.querySelector('div[govuk-select]').classList).not.toContain('govuk-form-group--error');
    },
  );
});
