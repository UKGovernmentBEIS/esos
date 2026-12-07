import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';

import { of } from 'rxjs';

import { CountyService } from '@core/services/county.service';
import { MockType } from '@testing';

import { SelectComponent } from 'govuk-components';

import { CountiesDirective } from './counties.directive';

const mockCountyService: MockType<CountyService> = {
  getUkCounties: jest.fn().mockReturnValue(
    of([
      {
        id: 1,
        name: 'Cyprus',
      },
      {
        id: 2,
        name: 'Greece',
      },
      {
        id: 3,
        name: 'Afghanistan',
      },
    ]),
  ),
};

describe('CountiesDirective', () => {
  let directive: CountiesDirective;
  let fixture: ComponentFixture<TestComponent>;

  @Component({
    standalone: false,
    template: '<div govuk-select esosCounties [formControl]="county" label="County"> </div>',
  })
  class TestComponent {
    county = new FormControl();
  }

  beforeEach(() => {
    fixture = TestBed.configureTestingModule({
      imports: [ReactiveFormsModule, SelectComponent],
      declarations: [CountiesDirective, TestComponent],
      providers: [{ provide: CountyService, useValue: mockCountyService }],
    }).createComponent(TestComponent);

    fixture.detectChanges();
    directive = fixture.debugElement.query(By.directive(CountiesDirective)).injector.get(CountiesDirective);
  });

  it('should create an instance', () => {
    expect(directive).toBeTruthy();
  });

  it('should assign counties to select', () => {
    const selectElement = fixture.debugElement.query(By.css('select'));
    expect((selectElement.nativeElement as HTMLSelectElement).options[1].label).toEqual('Cyprus');
  });
});
