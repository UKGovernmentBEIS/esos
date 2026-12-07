import { AsyncPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { map, Observable, switchMap, withLatestFrom } from 'rxjs';

import { AuthStore, selectUserRoleType } from '@core/store/auth';
import { RelatedContentComponent } from '@shared/components/related-content/related-content.component';
import { PageHeadingComponent } from '@shared/page-heading/page-heading.component';
import { PendingButtonDirective } from '@shared/pending-button.directive';
import { AccountStatusPipe } from '@shared/pipes/account-status.pipe';

import { ButtonDirective, LinkDirective } from 'govuk-components';

import {
  AccountStatus,
  OrganisationAccountDTO,
  RequestCreateActionProcessDTO,
  RequestCreateValidationResult,
  RequestDetailsDTO,
  RequestsService,
  UserStateDTO,
} from 'esos-api';

import { ProcessActionsService } from './process-actions.service';
import { getWorkflowPhase, processActionsDetailsTypesMap, WorkflowLabel, WorkflowMap } from './process-actions-map';

@Component({
  selector: 'esos-process-actions',
  templateUrl: './process-actions.component.html',
  imports: [
    AsyncPipe,
    PageHeadingComponent,
    PendingButtonDirective,
    ButtonDirective,
    LinkDirective,
    RouterLink,
    RelatedContentComponent,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProcessActionsComponent {
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly requestsService = inject(RequestsService);
  private readonly authStore = inject(AuthStore);
  private readonly processActionsService = inject(ProcessActionsService);

  accountId$ = this.activatedRoute.paramMap.pipe(map((parameters) => parameters.get('accountId')));
  userRoleType$ = this.authStore.pipe(selectUserRoleType);

  availableTasks$: Observable<WorkflowLabel[]> = this.accountId$.pipe(
    switchMap((accountId) => this.requestsService.getAvailableAccountWorkflows(+accountId)),
    withLatestFrom(
      this.authStore.pipe(
        selectUserRoleType,
        map((roleType) => this.userRoleWorkflowsMap[roleType]),
      ),
    ),
    map(([validationResults, userRoleWorkflowMessagesMap]) =>
      Object.entries(validationResults)
        .filter(([type]) => userRoleWorkflowMessagesMap[type])
        .map(([_type, result]) => {
          const type = _type as RequestCreateActionProcessDTO['requestCreateActionType'];
          return {
            ...userRoleWorkflowMessagesMap[type],
            type: type,
            errors: this.showErrorMessages(type, result) ? this.createErrorMessages(type, result) : undefined,
            showDisaggregatedTriggerPoint: this.showDisaggregatedTriggerPoint(type, result),
          };
        })
        .sort((a, b) => a.order - b.order),
    ),
  );

  availableTaskGroups$ = this.availableTasks$.pipe(
    map((tasks) => {
      const groups = [
        {
          id: 'PHASE_4',
          heading: 'Phase 4',
          tasks: tasks.filter((task) => getWorkflowPhase(task.type) === 'PHASE_4'),
        },
        {
          id: 'PHASE_3',
          heading: 'Phase 3',
          tasks: tasks.filter((task) => getWorkflowPhase(task.type) === 'PHASE_3'),
        },
        {
          id: 'OTHER',
          tasks: tasks.filter((task) => !getWorkflowPhase(task.type)),
        },
      ];
      return groups.filter((group) => group.tasks.length > 0);
    }),
  );

  private operatorsWorkflowMessagesMap: Partial<WorkflowMap> = {
    NOTIFICATION_OF_COMPLIANCE_P4: {
      title: 'Notification of Compliance',
      button: 'Start notification of compliance',
      order: 0,
    },
    ACTION_PLAN_P4: {
      title: 'Action Plan',
      button: 'Start action plan',
      order: 1,
    },
    PROGRESS_UPDATE_1_P4: {
      title: 'Progress Update 1',
      button: 'Start progress update 1',
      order: 2,
      disaggregatedTriggerPointText: 'I want to start Progress Update 1 as a disaggregated account',
    },
    PROGRESS_UPDATE_2_P4: {
      title: 'Progress Update 2',
      button: 'Start progress update 2',
      order: 3,
      disaggregatedTriggerPointText: 'I want to start Progress Update 2 as disaggregated undertaking',
    },
    PROGRESS_UPDATE_3_P4: {
      title: 'Progress Update 3',
      button: 'Start progress update 3',
      order: 4,
      disaggregatedTriggerPointText: 'I want to start Progress Update 3 as disaggregated undertaking',
    },
    NOTIFICATION_OF_COMPLIANCE_P3: {
      title: 'Notification of Compliance',
      button: 'Start notification of compliance',
      order: 5,
    },
    ACTION_PLAN_P3: {
      title: 'Action Plan',
      button: 'Start action plan',
      order: 6,
    },
    PROGRESS_UPDATE_1_P3: {
      title: 'Progress Update 1',
      button: 'Start progress update 1',
      order: 7,
      disaggregatedTriggerPointText: 'I want to start Progress Update 1 as disaggregated undertaking',
    },
    PROGRESS_UPDATE_2_P3: {
      title: 'Progress Update 2',
      button: 'Start progress update 2',
      order: 8,
      disaggregatedTriggerPointText: 'I want to start Progress Update 2 as disaggregated undertaking',
    },
  };

  private regulatorsWorkflowMessagesMap: Partial<WorkflowMap> = {
    ACCOUNT_CLOSURE: {
      title: 'Account closure',
      button: 'Start account closure',
      order: 0,
    },
  };

  private userRoleWorkflowsMap: Record<UserStateDTO['roleType'], Partial<WorkflowMap>> = {
    OPERATOR: this.operatorsWorkflowMessagesMap,
    REGULATOR: this.regulatorsWorkflowMessagesMap,
    VERIFIER: undefined,
  };

  onRequestButtonClick(requestType: RequestCreateActionProcessDTO['requestCreateActionType'], accountId: number) {
    this.processActionsService.processRequestCreateAction({ requestType, accountId });
  }

  private showErrorMessages(
    type: RequestCreateActionProcessDTO['requestCreateActionType'],
    result: RequestCreateValidationResult,
  ): boolean {
    return !result.valid || this.showDisaggregatedTriggerPoint(type, result);
  }

  private showDisaggregatedTriggerPoint(
    type: RequestCreateActionProcessDTO['requestCreateActionType'],
    result: RequestCreateValidationResult,
  ): boolean {
    switch (type) {
      case 'PROGRESS_UPDATE_1_P3':
      case 'PROGRESS_UPDATE_2_P3':
        return result.valid && !!result.prerequisiteRequests?.includes('ACTION_PLAN_P3');
      case 'PROGRESS_UPDATE_1_P4':
      case 'PROGRESS_UPDATE_2_P4':
        return result.valid && !!result.prerequisiteRequests?.includes('ACTION_PLAN_P4');
      default:
        return false;
    }
  }

  private createErrorMessages(
    currentRequestType: RequestCreateActionProcessDTO['requestCreateActionType'],
    result: RequestCreateValidationResult,
  ): string[] {
    const status = result?.accountStatus as unknown as OrganisationAccountDTO['status'];
    const typeString = this.getRequestTypeString(currentRequestType);

    if (status && !result?.applicableAccountStatuses?.includes(status as AccountStatus)) {
      const accountStatusString = new AccountStatusPipe().transform(status)?.toUpperCase();

      return [`You cannot start the ${typeString} while the account status is ${accountStatusString}.`];
    } else if (result.blockingRequests?.length || result.prerequisiteRequests?.length) {
      const blockingRequests = result.blockingRequests ?? [];
      const prerequisiteRequests = result.prerequisiteRequests ?? [];

      return [
        ...(blockingRequests.length
          ? [this.createErrorMessage(currentRequestType, blockingRequests, 'BLOCKING', result.valid)]
          : []),
        ...(prerequisiteRequests.length
          ? [this.createErrorMessage(currentRequestType, prerequisiteRequests, 'PREREQUISITE', result.valid)]
          : []),
      ];
    } else {
      return [`You cannot start the ${typeString}.`];
    }
  }

  private getRequestTypeString(requestType: RequestCreateActionProcessDTO['requestCreateActionType']) {
    return processActionsDetailsTypesMap[requestType as RequestDetailsDTO['requestType']];
  }

  private createErrorMessage(
    currentRequestType: RequestCreateActionProcessDTO['requestCreateActionType'],
    relatedRequestTypeArr:
      | RequestCreateValidationResult['blockingRequests']
      | RequestCreateValidationResult['prerequisiteRequests'],
    kind: 'BLOCKING' | 'PREREQUISITE',
    valid: boolean,
  ): string {
    const currentRequestTypeString = this.getRequestTypeString(currentRequestType);
    const relatedRequestTypeString = new Intl.ListFormat('en-GB', {
      style: 'long',
      type: 'conjunction',
    }).format(
      relatedRequestTypeArr.map((type) =>
        this.getRequestTypeString(type as RequestCreateActionProcessDTO['requestCreateActionType']),
      ),
    );

    if (!valid && kind === 'BLOCKING' && relatedRequestTypeArr.some((el) => el === currentRequestType))
      return `You cannot start the ${currentRequestTypeString} as it is already in progress or has been completed.`;
    if (!valid && kind === 'BLOCKING')
      return `You cannot start the ${currentRequestTypeString} as there is a ${relatedRequestTypeString} already in progress or completed.`;
    if (kind === 'PREREQUISITE')
      return `You cannot start the ${currentRequestTypeString} if you haven't submitted the ${relatedRequestTypeString}.`;
    if (!valid)
      return `You cannot start the ${currentRequestTypeString} as the current date falls outside the initiation window.`;
  }
}
