import { ChangeDetectionStrategy, Component } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { qualificationPhaseFromRouteData } from '@accounts/organisation-account-application/qualification-status-content-map';
import { requestTaskQuery, RequestTaskStore } from '@common/request-task/+state';
import { OrganisationQualificationReasonFormComponent } from '@shared/components/organisation-qualification-reason-form/organisation-qualification-reason-form.component';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { UpdateOrganisationAccountTaskPayload } from '@tasks/update-organisation-account/update-organisation-account.types';
import produce from 'immer';

import { ORGANISATION_DETAILS_SUBTASK_NAME, OrganisationDetailsStep } from '../organisation-details.helper';
import { QUALIFICATION_REASON_CONTENT } from './qualification-reason-content';

@Component({
  selector: 'esos-update-organisation-account-qualification-reason',
  imports: [OrganisationQualificationReasonFormComponent],
  templateUrl: './qualification-reason.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QualificationReasonComponent {
  protected readonly headerCaption = QUALIFICATION_REASON_CONTENT.headerCaption;
  protected readonly accountId = this.store.select(requestTaskQuery.selectRequestInfo)()?.accountId;

  constructor(
    private readonly service: UpdateOrganisationAccountService,
    private readonly route: ActivatedRoute,
    private readonly store: RequestTaskStore,
  ) {}

  onSubmit(formGroup: UntypedFormGroup): void {
    if (!formGroup.valid) {
      return;
    }

    const routePhase = this.route.snapshot.data.phase as 3 | 4;
    const phase = qualificationPhaseFromRouteData(routePhase);
    const reason = formGroup.get('reason').value as string;

    this.service.saveSubtask({
      subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
      currentStep:
        routePhase === 3
          ? OrganisationDetailsStep.QUALIFICATION_PHASE_3_REASON
          : OrganisationDetailsStep.QUALIFICATION_PHASE_4_REASON,
      route: this.route,
      payload: produce(this.service.payload, (payload: UpdateOrganisationAccountTaskPayload) => {
        const existing = payload.updatedDetails?.qualificationStatuses ?? [];
        payload.updatedDetails = {
          ...payload.updatedDetails,
          qualificationStatuses: existing.map((entry) => (entry.phase === phase ? { ...entry, reason } : entry)),
        };
      }),
    });
  }
}
