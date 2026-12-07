import { RequestCreateActionProcessDTO, RequestDetailsDTO } from 'esos-api';

export const processActionsDetailsTypesMap: Partial<Record<RequestDetailsDTO['requestType'], string>> = {
  ORGANISATION_ACCOUNT_OPENING: 'Account Creation',
  NOTIFICATION_OF_COMPLIANCE_P3: 'Notification of Compliance',
  ACTION_PLAN_P3: 'Action Plan',
  ACCOUNT_CLOSURE: 'Account closure',
  PROGRESS_UPDATE_1_P3: 'Progress Update 1',
  PROGRESS_UPDATE_2_P3: 'Progress Update 2',
  NOTIFICATION_OF_COMPLIANCE_P4: 'Notification of Compliance',
  ACTION_PLAN_P4: 'Action Plan',
  PROGRESS_UPDATE_1_P4: 'Progress Update 1',
  PROGRESS_UPDATE_2_P4: 'Progress Update 2',
  PROGRESS_UPDATE_3_P4: 'Progress Update 3',
};

export interface WorkflowLabel {
  title: string;
  button: string;
  type: RequestCreateActionProcessDTO['requestCreateActionType'];
  errors: string[];
  order: number;
  disaggregatedTriggerPointText?: string;
  showDisaggregatedTriggerPoint?: boolean;
}

export type WorkflowMap = Omit<
  Record<RequestDetailsDTO['requestType'], Partial<WorkflowLabel>>,
  'SYSTEM_MESSAGE_NOTIFICATION'
>;

type WorkflowType = RequestDetailsDTO['requestType'] | RequestCreateActionProcessDTO['requestCreateActionType'];

export type WorkflowPhase = 'PHASE_3' | 'PHASE_4';

export const getWorkflowPhase = (workflowType: WorkflowType): WorkflowPhase | undefined => {
  if (workflowType.endsWith('_P3')) return 'PHASE_3';
  if (workflowType.endsWith('_P4')) return 'PHASE_4';
  return undefined;
};
