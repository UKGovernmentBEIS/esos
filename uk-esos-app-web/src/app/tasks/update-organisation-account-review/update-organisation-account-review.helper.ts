import { QUALIFICATION_STATUS_CONTENT_MAP } from '@accounts/organisation-account-application/qualification-status-content-map';
import { ClassificationTypePipe } from '@shared/pipes/classification-type.pipe';
import { CompetentAuthorityLocationPipe } from '@shared/pipes/competent-authority-location.pipe';
import { isEqual } from 'lodash-es';

import { OrganisationAccountPayload, QualificationStatusDTO } from 'esos-api';

import {
  OrganisationDetailsChangeRow,
  REGISTERED_AT_COMPANIES_HOUSE_LABELS,
} from './update-organisation-account-review-task-content';

const QUALIFICATION_PHASES: QualificationStatusDTO['phase'][] = ['PHASE_3', 'PHASE_4'];

const entryFor = (details: OrganisationAccountPayload, phase: QualificationStatusDTO['phase']) =>
  details?.qualificationStatuses?.find((status) => status.phase === phase);

const classificationType = new ClassificationTypePipe();
const competentAuthorityLocation = new CompetentAuthorityLocationPipe();

const registeredLabel = (details: OrganisationAccountPayload): string =>
  details?.registrationNumber ? REGISTERED_AT_COMPANIES_HOUSE_LABELS.yes : REGISTERED_AT_COMPANIES_HOUSE_LABELS.no;

const activityCodes = (details: OrganisationAccountPayload): string[] =>
  [
    `Classification type: ${classificationType.transform(details?.type)}`,
    details?.type === 'OTHER' ? `Classification name: ${details?.otherTypeName}` : null,
    `Codes: ${(details?.codes ?? []).join(', ')}`,
  ].filter(Boolean);

const address = (details: OrganisationAccountPayload): string[] => [details?.line1, details?.line2].filter(Boolean);

const toLineArr = (value: string | undefined | null): string[] => (value ? [value] : []);

const row = (field: string, current: string[], changed: string[]): OrganisationDetailsChangeRow => ({
  field,
  currentValue: current,
  changedValue: isEqual(current, changed) ? null : changed,
});

export function getOrganisationDetailsChanges(
  originalDetails: OrganisationAccountPayload,
  updatedDetails: OrganisationAccountPayload,
): OrganisationDetailsChangeRow[] {
  if (!originalDetails || !updatedDetails) {
    return [];
  }

  const rows: OrganisationDetailsChangeRow[] = [
    row(
      'Is the UK organisation registered at Companies House?',
      [registeredLabel(originalDetails)],
      [registeredLabel(updatedDetails)],
    ),
    row(
      'Company Registration Number',
      toLineArr(originalDetails.registrationNumber),
      toLineArr(updatedDetails.registrationNumber),
    ),
    row('Organisation name', [originalDetails.name], [updatedDetails.name]),
    row('Activity codes', activityCodes(originalDetails), activityCodes(updatedDetails)),
    row('Address', address(originalDetails), address(updatedDetails)),
    row('Town or city', [originalDetails.city], [updatedDetails.city]),
    row('County (optional)', toLineArr(originalDetails.county), toLineArr(updatedDetails.county)),
    row('Postcode', [originalDetails.postcode], [updatedDetails.postcode]),
    row(
      'Location of registered office or principal place of activity',
      [competentAuthorityLocation.transform(originalDetails.competentAuthority)],
      [competentAuthorityLocation.transform(updatedDetails.competentAuthority)],
    ),
  ];

  QUALIFICATION_PHASES.forEach((phase) => {
    const originalEntry = entryFor(originalDetails, phase);
    const updatedEntry = entryFor(updatedDetails, phase);
    const answer = (qualified: boolean | undefined) => (qualified === undefined ? [] : [qualified ? 'Yes' : 'No']);

    rows.push(
      row(
        QUALIFICATION_STATUS_CONTENT_MAP[phase].questionHeading,
        answer(originalEntry?.qualified),
        answer(updatedEntry?.qualified),
      ),
    );
    rows.push(
      row(
        QUALIFICATION_STATUS_CONTENT_MAP[phase].reasonHeading,
        toLineArr(originalEntry?.reason),
        toLineArr(updatedEntry?.reason),
      ),
    );
  });
  return rows.filter((entry) => entry.currentValue.length > 0 || entry.changedValue?.length > 0);
}
