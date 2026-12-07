import { QUALIFICATION_STATUS_CONTENT_MAP } from '@accounts/organisation-account-application/qualification-status-content-map';

import { OrganisationAccountPayload } from 'esos-api';

import { getOrganisationDetailsChanges } from './update-organisation-account-review.helper';
import { OrganisationDetailsChangeRow } from './update-organisation-account-review-task-content';

describe('getOrganisationDetailsChanges', () => {
  const baseDetails: OrganisationAccountPayload = {
    registrationNumber: 'TEST_REG_NUM',
    name: 'TEST_NAME',
    type: 'SIC',
    codes: ['01110', '01120'],
    line1: 'TEST_LINE_1',
    line2: 'TEST_LINE_2',
    city: 'TEST_CITY',
    county: 'TEST_COUNTY',
    postcode: 'TEST_PC',
    competentAuthority: 'ENGLAND',
    qualificationStatuses: [
      { phase: 'PHASE_3', qualified: true },
      { phase: 'PHASE_4', qualified: false, reason: 'TEST_PHASE_4_REASON' },
    ],
  } as OrganisationAccountPayload;

  const findRow = (rows: OrganisationDetailsChangeRow[], field: string) => rows.find((row) => row.field === field);

  it('should return an empty array when either side is missing', () => {
    expect(getOrganisationDetailsChanges(null, baseDetails)).toEqual([]);
    expect(getOrganisationDetailsChanges(baseDetails, null)).toEqual([]);
    expect(getOrganisationDetailsChanges(undefined, undefined)).toEqual([]);
  });

  it('should mark every row as unchanged when the two payloads are identical', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, { ...baseDetails });

    expect(rows.length).toBeGreaterThan(0);
    expect(rows.every((row) => row.changedValue === null)).toEqual(true);
  });

  it('should mark only the fields that actually differ', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, { ...baseDetails, name: 'TEST_NEW_NAME' });

    expect(findRow(rows, 'Organisation name')).toEqual({
      field: 'Organisation name',
      currentValue: ['TEST_NAME'],
      changedValue: ['TEST_NEW_NAME'],
    });
    expect(findRow(rows, 'Postcode').changedValue).toBeNull();
    expect(findRow(rows, 'Town or city').changedValue).toBeNull();
  });

  it('should detect a company registration number change', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, { ...baseDetails, registrationNumber: 'TEST_NEW_CRN' });

    expect(findRow(rows, 'Company Registration Number')).toEqual({
      field: 'Company Registration Number',
      currentValue: ['TEST_REG_NUM'],
      changedValue: ['TEST_NEW_CRN'],
    });
  });

  it('should flip the Companies House answer when the registration number is removed', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, { ...baseDetails, registrationNumber: null });
    const row = findRow(rows, 'Is the UK organisation registered at Companies House?');

    expect(row.currentValue).toEqual(['Yes']);
    expect(row.changedValue).toEqual([
      'No, the organisation is not registered and does not have a Company Registration Number',
    ]);
  });

  it('should render the address as multiple lines and detect a change in any of them', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, { ...baseDetails, line2: 'TEST_NEW_LINE_2' });

    expect(findRow(rows, 'Address')).toEqual({
      field: 'Address',
      currentValue: ['TEST_LINE_1', 'TEST_LINE_2'],
      changedValue: ['TEST_LINE_1', 'TEST_NEW_LINE_2'],
    });
  });

  it('should detect activity code changes', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, { ...baseDetails, codes: ['01110'] });
    const row = findRow(rows, 'Activity codes');

    expect(row.currentValue).toEqual(['Classification type: SIC', 'Codes: 01110, 01120']);
    expect(row.changedValue).toEqual(['Classification type: SIC', 'Codes: 01110']);
  });

  it('should include the classification name only for the OTHER type', () => {
    const other = { ...baseDetails, type: 'OTHER', otherTypeName: 'TEST_OTHER' } as OrganisationAccountPayload;
    const rows = getOrganisationDetailsChanges(baseDetails, other);

    expect(findRow(rows, 'Activity codes').changedValue).toContain('Classification name: TEST_OTHER');
  });

  it('should translate the competent authority to its location label', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, { ...baseDetails, competentAuthority: 'WALES' });
    const row = findRow(rows, 'Location of registered office or principal place of activity');

    expect(row.currentValue).toEqual(['England']);
    expect(row.changedValue).toEqual(['Wales']);
  });

  it('should detect qualification status changes', () => {
    const rows = getOrganisationDetailsChanges(baseDetails, {
      ...baseDetails,
      qualificationStatuses: [
        { phase: 'PHASE_3', qualified: false, reason: 'TEST_PHASE_3_REASON' },
        { phase: 'PHASE_4', qualified: false, reason: 'TEST_PHASE_4_REASON' },
      ],
    } as OrganisationAccountPayload);

    const answerRow = findRow(rows, QUALIFICATION_STATUS_CONTENT_MAP.PHASE_3.questionHeading);
    expect(answerRow.currentValue).toEqual(['Yes']);
    expect(answerRow.changedValue).toEqual(['No']);

    const reasonRow = findRow(rows, QUALIFICATION_STATUS_CONTENT_MAP.PHASE_3.reasonHeading);
    expect(reasonRow.currentValue).toEqual([]);
    expect(reasonRow.changedValue).toEqual(['TEST_PHASE_3_REASON']);

    expect(findRow(rows, QUALIFICATION_STATUS_CONTENT_MAP.PHASE_4.questionHeading).changedValue).toBeNull();
  });

  it('should not throw when a qualification status is absent on either side', () => {
    const withoutStatuses = { ...baseDetails, qualificationStatuses: [] } as OrganisationAccountPayload;

    expect(() => getOrganisationDetailsChanges(withoutStatuses, baseDetails)).not.toThrow();
    expect(() => getOrganisationDetailsChanges(baseDetails, withoutStatuses)).not.toThrow();
  });

  it('should drop rows that are empty on both sides', () => {
    const withoutCounty = { ...baseDetails, county: null } as OrganisationAccountPayload;
    const rows = getOrganisationDetailsChanges(withoutCounty, { ...withoutCounty });

    expect(findRow(rows, 'County (optional)')).toBeUndefined();
  });
});
