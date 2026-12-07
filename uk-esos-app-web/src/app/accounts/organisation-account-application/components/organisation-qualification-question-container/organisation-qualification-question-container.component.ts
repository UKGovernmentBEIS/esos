import { ChangeDetectionStrategy, Component } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { qualificationPhaseFromRouteData } from '@accounts/organisation-account-application/qualification-status-content-map';
import { OrganisationQualificationQuestionFormComponent } from '@shared/components/organisation-qualification-question-form/organisation-qualification-question-form.component';

import { OrganisationAccountStore } from '../../+state';

@Component({
  selector: 'esos-organisation-qualification-question-container',
  template: `<esos-organisation-qualification-question-form
    (submitForm)="onSubmit($event)"
  ></esos-organisation-qualification-question-form>`,
  imports: [OrganisationQualificationQuestionFormComponent],
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrganisationQualificationQuestionContainerComponent {
  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly organisationAccountStore: OrganisationAccountStore,
  ) {}

  onSubmit(formGroup: UntypedFormGroup): void {
    if (!formGroup.valid) {
      return;
    }
    const routePhase = this.route.snapshot.data.phase as 3 | 4;
    const phase = qualificationPhaseFromRouteData(routePhase);

    if (formGroup.dirty) {
      const answer = formGroup.get('answer').value;
      this.organisationAccountStore.upsertQualificationStatusEntry(phase, {
        qualified: answer,
        ...(answer === true ? { reason: null } : {}),
      });
    }

    const answer = this.organisationAccountStore.state.qualificationStatus.find(
      (entry) => entry.phase === phase,
    )?.qualified;
    const nextRoute =
      answer === false
        ? routePhase === 3
          ? '../phase-3-reason'
          : '../phase-4-reason'
        : routePhase === 3
          ? '../phase-4'
          : '../summary';

    this.router.navigate([nextRoute], { relativeTo: this.route });
  }
}
