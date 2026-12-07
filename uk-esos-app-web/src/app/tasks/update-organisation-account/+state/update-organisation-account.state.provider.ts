import { inject, Injectable } from '@angular/core';

import { RequestTaskStore } from '@common/request-task/+state';
import { QualificationStatus } from '@shared/interfaces';
import { OrganisationAccountStateProvider } from '@shared/providers/organisation-account.state.provider';

import { CountyAddressDTO, OrganisationAccountDTO } from 'esos-api';

import { updateOrganisationAccountQuery } from './update-organisation-account.selectors';

@Injectable()
export class UpdateOrganisationAccountTaskStateProvider implements OrganisationAccountStateProvider {
  private readonly store = inject(RequestTaskStore);

  private get updatedDetails() {
    return this.store.select(updateOrganisationAccountQuery.selectUpdatedDetails)();
  }

  private get originalDetails() {
    return this.store.select(updateOrganisationAccountQuery.selectPayload)()?.originalDetails;
  }

  get name(): string {
    return this.updatedDetails?.name;
  }

  get competentAuthority(): OrganisationAccountDTO['competentAuthority'] {
    return this.updatedDetails?.competentAuthority;
  }

  get address(): CountyAddressDTO {
    const updatedDetails = this.updatedDetails;

    return {
      line1: updatedDetails?.line1,
      line2: updatedDetails?.line2,
      city: updatedDetails?.city,
      county: updatedDetails?.county,
      postcode: updatedDetails?.postcode,
    };
  }

  get registrationStatus(): boolean {
    const updatedDetails = this.updatedDetails;

    return updatedDetails ? !!updatedDetails.registrationNumber : null;
  }

  get registrationNumber(): string {
    return this.updatedDetails?.registrationNumber;
  }

  get type(): OrganisationAccountDTO['type'] {
    return this.updatedDetails?.type;
  }

  get otherTypeName(): OrganisationAccountDTO['otherTypeName'] {
    return this.updatedDetails?.otherTypeName;
  }

  get codes(): OrganisationAccountDTO['codes'] {
    return this.updatedDetails?.codes;
  }

  /**
   * Only feeds the qualification forms with their initial values. Phases that have not been answered yet in this
   * task, such as the last one right after the wizard has been restarted, fall back to the current account values so
   * that the question is prefilled. The fallback is never treated as an answer, since the subtask status is derived
   * from the task payload rather than from here.
   */
  get qualificationStatus(): QualificationStatus {
    const originalEntries = this.originalDetails?.qualificationStatuses ?? [];
    const answeredEntries = this.updatedDetails?.qualificationStatuses ?? [];
    const prefillEntries = originalEntries.filter(
      (entry) => !answeredEntries.some((answered) => answered.phase === entry.phase),
    );

    return [...answeredEntries, ...prefillEntries].map((entry) => ({
      phase: entry.phase,
      qualified: entry.qualified,
      reason:
        entry.reason ?? (entry.qualified ? null : originalEntries.find((o) => o.phase === entry.phase)?.reason) ?? null,
    }));
  }
}
