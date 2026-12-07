import { ChangeDetectionStrategy, Component } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { qualificationPhaseFromRouteData } from '@accounts/organisation-account-application/qualification-status-content-map';
import { OrganisationQualificationQuestionFormComponent } from '@shared/components/organisation-qualification-question-form/organisation-qualification-question-form.component';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { UpdateOrganisationAccountTaskPayload } from '@tasks/update-organisation-account/update-organisation-account.types';
import produce from 'immer';

import { ORGANISATION_DETAILS_SUBTASK_NAME, OrganisationDetailsStep } from '../organisation-details.helper';
import { QUALIFICATION_CONTENT } from './qualification-content';

@Component({
  selector: 'esos-update-organisation-account-qualification',
  imports: [OrganisationQualificationQuestionFormComponent],
  templateUrl: './qualification.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QualificationComponent {
  protected readonly headerCaption = QUALIFICATION_CONTENT.headerCaption;

  constructor(
    private readonly service: UpdateOrganisationAccountService,
    private readonly route: ActivatedRoute,
  ) {}

  onSubmit(formGroup: UntypedFormGroup): void {
    if (!formGroup.valid) {
      return;
    }

    const routePhase = this.route.snapshot.data.phase as 3 | 4;
    const phase = qualificationPhaseFromRouteData(routePhase);
    const qualified = formGroup.get('answer').value as boolean;

    this.service.saveSubtask({
      subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
      currentStep:
        routePhase === 3
          ? OrganisationDetailsStep.QUALIFICATION_PHASE_3
          : OrganisationDetailsStep.QUALIFICATION_PHASE_4,
      route: this.route,
      payload: produce(this.service.payload, (payload: UpdateOrganisationAccountTaskPayload) => {
        const existing = payload.updatedDetails?.qualificationStatuses ?? [];
        const previousEntry = existing.find((entry) => entry.phase === phase);
        const updatedEntry = {
          phase,
          qualified,
          reason: qualified ? undefined : previousEntry?.reason,
        };
        payload.updatedDetails = {
          ...payload.updatedDetails,
          qualificationStatuses: previousEntry
            ? existing.map((entry) => (entry.phase === phase ? updatedEntry : entry))
            : [...existing, updatedEntry],
        };
      }),
    });
  }
}
