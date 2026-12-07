import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';

import { firstValueFrom, Observable, of } from 'rxjs';

import { RequestTaskStore } from '@common/request-task/+state';

import { ReferenceDataService } from 'esos-api';

import { mockStateBuild } from '../../testing/mock-data';
import { invalidSicCodesResolver } from './organisation-details-invalid-sic-codes.resolver';

describe('invalidSicCodesResolver', () => {
  const referenceDataService: Partial<jest.Mocked<ReferenceDataService>> = {
    getInvalidSicCodes: jest.fn(),
  };

  const resolve = () =>
    firstValueFrom(
      TestBed.runInInjectionContext(() =>
        invalidSicCodesResolver({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
      ) as Observable<string[]>,
    );

  beforeEach(() => {
    referenceDataService.getInvalidSicCodes.mockReset().mockReturnValue(of(['99999']));

    TestBed.configureTestingModule({
      providers: [RequestTaskStore, { provide: ReferenceDataService, useValue: referenceDataService }],
    });
  });

  it('should return the invalid SIC codes of the payload', async () => {
    TestBed.inject(RequestTaskStore).setState(mockStateBuild({ type: 'SIC', codes: ['01110', '99999'] }));

    await expect(resolve()).resolves.toEqual(['99999']);
    expect(referenceDataService.getInvalidSicCodes).toHaveBeenCalledWith(['01110', '99999']);
  });

  it('should not call the API for OTHER classification codes', async () => {
    TestBed.inject(RequestTaskStore).setState(mockStateBuild({ type: 'OTHER', codes: ['ABC'] }));

    await expect(resolve()).resolves.toEqual([]);
    expect(referenceDataService.getInvalidSicCodes).not.toHaveBeenCalled();
  });
});
