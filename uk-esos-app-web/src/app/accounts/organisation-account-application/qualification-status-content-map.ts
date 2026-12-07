import { QualificationPhase } from '@shared/interfaces';

export const QUALIFICATION_STATUS_CONTENT_MAP: Record<
  QualificationPhase,
  {
    questionHeading: string;
    reasonHeading: string;
    yesLabel: string;
    noLabel: string;
    changeAnswerAriaLabel: string;
    changeReasonAriaLabel: string;
  }
> = {
  PHASE_3: {
    questionHeading: 'Did your organisation qualify for the third compliance period of ESOS as of 31st December 2022?',
    reasonHeading: 'Explain why your organisation did not qualify for the third compliance period',
    yesLabel: 'Yes, the organisation qualifies for ESOS and there is a notification outstanding',
    noLabel: 'No, the organisation did not qualify for ESOS',
    changeAnswerAriaLabel: 'Change qualification status for the third compliance period',
    changeReasonAriaLabel: 'Change reason for not qualifying for the third compliance period',
  },
  PHASE_4: {
    questionHeading: 'Did your organisation qualify for the fourth compliance period of ESOS as of 31st December 2026?',
    reasonHeading: 'Explain why your organisation did not qualify for the fourth compliance period',
    yesLabel: 'Yes, the organisation qualifies for ESOS and will submit a notification',
    noLabel: 'No, the organisation does not qualify for ESOS',
    changeAnswerAriaLabel: 'Change qualification status for the fourth compliance period',
    changeReasonAriaLabel: 'Change reason for not qualifying for the fourth compliance period',
  },
};

/**
 * Route `data.phase` is kept as a plain number (3, 4, ...) so the wizard route config doesn't
 * need to change; this bridges it to the `QualificationPhase` enum used by the content map and
 * by `QualificationStatus` array entries.
 */
export function qualificationPhaseFromRouteData(routePhase: number): QualificationPhase {
  return `PHASE_${routePhase}` as QualificationPhase;
}
