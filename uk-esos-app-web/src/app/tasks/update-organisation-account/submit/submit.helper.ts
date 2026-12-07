import { OrganisationAccountPayload, QualificationStatusDTO } from 'esos-api';

import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';

const QUALIFICATION_PHASES: QualificationStatusDTO['phase'][] = ['PHASE_3', 'PHASE_4'];

const isRegisteredAtCompaniesHouse = (details: OrganisationAccountPayload): boolean => !!details?.registrationNumber;

const qualifiedForPhase = (
  details: OrganisationAccountPayload,
  phase: QualificationStatusDTO['phase'],
): boolean | undefined => details?.qualificationStatuses?.find((status) => status.phase === phase)?.qualified;

export function requiresRegulatorApproval(payload: UpdateOrganisationAccountTaskPayload): boolean {
  const originalDetails = payload?.originalDetails;
  const updatedDetails = payload?.updatedDetails;

  if (!originalDetails || !updatedDetails) {
    return false;
  }

  if (isRegisteredAtCompaniesHouse(originalDetails) !== isRegisteredAtCompaniesHouse(updatedDetails)) {
    return true;
  }

  if ((originalDetails.registrationNumber ?? null) !== (updatedDetails.registrationNumber ?? null)) {
    return true;
  }

  return QUALIFICATION_PHASES.some(
    (phase) => qualifiedForPhase(originalDetails, phase) !== qualifiedForPhase(updatedDetails, phase),
  );
}
