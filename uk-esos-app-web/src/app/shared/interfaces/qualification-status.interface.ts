export type QualificationPhase = 'PHASE_3' | 'PHASE_4';

export interface QualificationStatusEntry {
  phase: QualificationPhase;
  qualified: boolean | null;
  reason: string | null;
}

export type QualificationStatus = QualificationStatusEntry[];
