import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { of } from 'rxjs';

import { RequestTaskStore } from '@common/request-task/+state';
import { accountRegistrationNumberExistsMessageError } from '@shared/errors/organisation-account-application-business-error';
import { HouseCompanyDetailsService } from '@shared/services/house-company-details-service/house-company-details.service';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { ActivatedRouteStub, MockType } from '@testing';

import { CompanyProfileDTO, OrganisationAccountsService } from 'esos-api';

import { mockStateBuild, mockUpdateOrganisationAccountPayload } from '../../../testing/mock-data';
import { RegistrationNumberComponent } from './registration-number.component';

describe('RegistrationNumberComponent', () => {
  let component: RegistrationNumberComponent;
  let fixture: ComponentFixture<RegistrationNumberComponent>;
  let store: RequestTaskStore;
  let payload = mockUpdateOrganisationAccountPayload;

  const activatedRoute = new ActivatedRouteStub();

  const taskService: MockType<UpdateOrganisationAccountService> = {
    saveSubtask: jest.fn().mockImplementation(),
    get payload() {
      return payload;
    },
  };

  const houseCompanyDetailsService: MockType<HouseCompanyDetailsService> = {
    getCompanyProfile: jest.fn().mockReturnValue(of({})),
    checkCompanyReferenceNumber: jest.fn().mockReturnValue(of(null)),
  };

  const accountsService: Partial<MockType<OrganisationAccountsService>> = {
    isExistingAccountRegistrationNumber: jest.fn(),
  };

  beforeEach(() => {
    payload = mockUpdateOrganisationAccountPayload;
    jest.mocked(accountsService.isExistingAccountRegistrationNumber).mockReturnValue(of(false));
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        RequestTaskStore,
        { provide: UpdateOrganisationAccountService, useValue: taskService },
        { provide: HouseCompanyDetailsService, useValue: houseCompanyDetailsService },
        { provide: OrganisationAccountsService, useValue: accountsService },
        { provide: ActivatedRoute, useValue: activatedRoute },
      ],
    });

    store = TestBed.inject(RequestTaskStore);
    store.setState(mockStateBuild(undefined, { registrationNumber: '12345678' }));

    fixture = TestBed.createComponent(RegistrationNumberComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should prefill the form from the task payload', () => {
    expect(component.form.get('registrationNumberExist').value).toBe(true);
    expect(component.form.get('registrationNumber').value).toEqual('12345678');
  });

  it('should preserve updated organisation details when the registration number is unchanged', () => {
    const updatedDetails = {
      ...mockUpdateOrganisationAccountPayload.updatedDetails,
      name: 'Edited organisation name',
      line1: 'Edited address',
      codes: ['12345'],
    };
    payload = { ...mockUpdateOrganisationAccountPayload, updatedDetails };

    component.onSubmit();

    expect(houseCompanyDetailsService.getCompanyProfile).not.toHaveBeenCalled();
    expect(taskService.saveSubtask).toHaveBeenCalledWith(
      expect.objectContaining({
        payload: expect.objectContaining({
          updatedDetails: expect.objectContaining({
            name: 'Edited organisation name',
            line1: 'Edited address',
            codes: ['12345'],
            registrationNumber: '12345678',
          }),
        }),
      }),
    );
  });

  it('should fetch company details when the registration number has changed', () => {
    const companyProfile: CompanyProfileDTO = {
      name: 'Companies House name',
      address: { line1: 'Companies House address' },
    };
    jest.mocked(houseCompanyDetailsService.getCompanyProfile).mockReturnValue(of(companyProfile));
    component.form.get('registrationNumber').setValue('87654321');

    component.onSubmit();

    expect(houseCompanyDetailsService.getCompanyProfile).toHaveBeenCalledWith('87654321');
  });

  it('should not check for an existing account when the registration number is the original one', () => {
    const control = component.form.get('registrationNumber');
    control.setValue('12345678');

    expect(accountsService.isExistingAccountRegistrationNumber).not.toHaveBeenCalled();
    expect(control.hasError('registrationNumberExists')).toBe(false);
  });

  it('should show an error when the registration number belongs to another account', () => {
    jest.mocked(accountsService.isExistingAccountRegistrationNumber).mockReturnValue(of(true));
    const control = component.form.get('registrationNumber');
    control.setValue('87654321');

    expect(accountsService.isExistingAccountRegistrationNumber).toHaveBeenCalledWith('87654321');
    expect(control.getError('registrationNumberExists')).toEqual(accountRegistrationNumberExistsMessageError);
  });

  it('should not show an error when the registration number is not used by another account', () => {
    const control = component.form.get('registrationNumber');
    control.setValue('87654321');

    expect(accountsService.isExistingAccountRegistrationNumber).toHaveBeenCalledWith('87654321');
    expect(control.hasError('registrationNumberExists')).toBe(false);
  });
});
