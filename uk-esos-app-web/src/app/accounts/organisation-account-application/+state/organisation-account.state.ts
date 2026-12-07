import { QualificationPhase, QualificationStatus } from '@shared/interfaces';

import { CountyAddressDTO, OrganisationAccountDTO } from 'esos-api';

import { QUALIFICATION_STATUS_CONTENT_MAP } from '../qualification-status-content-map';

export interface OrganisationAccountOpeningApplicationState {
  registrationStatus: boolean;
  registrationNumber?: string;
  name: string;
  address: CountyAddressDTO;
  competentAuthority: OrganisationAccountDTO['competentAuthority'];
  type: OrganisationAccountDTO['type'];
  otherTypeName?: OrganisationAccountDTO['otherTypeName'];
  codes: OrganisationAccountDTO['codes'];
  qualificationStatus: QualificationStatus;
}

export const initialState: OrganisationAccountOpeningApplicationState = {
  registrationStatus: null,
  registrationNumber: null,
  name: null,
  address: {
    line1: null,
    line2: null,
    city: null,
    county: null,
    postcode: null,
  },
  competentAuthority: 'ENGLAND', // Defaulted to 'ENGLAND', can be changed as necessary.
  type: null,
  otherTypeName: null,
  codes: [],
  qualificationStatus: (Object.keys(QUALIFICATION_STATUS_CONTENT_MAP) as QualificationPhase[]).map((phase) => ({
    phase,
    qualified: null,
    reason: null,
  })),
};
