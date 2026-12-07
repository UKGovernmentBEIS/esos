import { ChangeDetectionStrategy, Component } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { qualificationPhaseFromRouteData } from '@accounts/organisation-account-application/qualification-status-content-map';
import { OrganisationQualificationReasonFormComponent } from '@shared/components/organisation-qualification-reason-form/organisation-qualification-reason-form.component';

import { OrganisationAccountStore } from '../../+state';

@Component({
  selector: 'esos-organisation-qualification-reason-container',
  template: `<esos-organisation-qualification-reason-form
    (submitForm)="onSubmit($event)"
  ></esos-organisation-qualification-reason-form>`,
  imports: [OrganisationQualificationReasonFormComponent],
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class OrganisationQualificationReasonContainerComponent {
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
      const reason = formGroup.get('reason').value;
      this.organisationAccountStore.upsertQualificationStatusEntry(phase, { reason });
    }

    this.router.navigate([routePhase === 3 ? '../phase-4' : '../summary'], { relativeTo: this.route });
  }
}
