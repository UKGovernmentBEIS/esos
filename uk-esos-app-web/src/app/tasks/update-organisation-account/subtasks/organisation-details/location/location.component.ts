import { ChangeDetectionStrategy, Component } from '@angular/core';
import { UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { OrganisationLocationFormComponent } from '@shared/components/organisation-location-form';
import { UpdateOrganisationAccountService } from '@tasks/update-organisation-account/services/update-organisation-account.service';
import { UpdateOrganisationAccountTaskPayload } from '@tasks/update-organisation-account/update-organisation-account.types';
import produce from 'immer';

import { ORGANISATION_DETAILS_SUBTASK_NAME, OrganisationDetailsStep } from '../organisation-details.helper';
import { LOCATION_CONTENT } from './location-content';

@Component({
  selector: 'esos-update-organisation-account-location',
  imports: [OrganisationLocationFormComponent],
  templateUrl: './location.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LocationComponent {
  protected readonly headerCaption = LOCATION_CONTENT.headerCaption;

  constructor(
    private readonly service: UpdateOrganisationAccountService,
    private readonly route: ActivatedRoute,
  ) {}

  onSubmit(formGroup: UntypedFormGroup): void {
    if (!formGroup.valid) {
      return;
    }

    const competentAuthority = formGroup.get('location').value;

    this.service.saveSubtask({
      subtask: ORGANISATION_DETAILS_SUBTASK_NAME,
      currentStep: OrganisationDetailsStep.LOCATION,
      route: this.route,
      payload: produce(this.service.payload, (payload: UpdateOrganisationAccountTaskPayload) => {
        payload.updatedDetails = {
          ...payload.updatedDetails,
          competentAuthority,
        };
      }),
    });
  }
}
