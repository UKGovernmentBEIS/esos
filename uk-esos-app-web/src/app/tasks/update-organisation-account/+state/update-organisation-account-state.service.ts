import { Injectable } from '@angular/core';

import { TaskStateService } from '@common/forms/services/task-state.service';

import { UpdateOrganisationAccountTaskPayload } from '../update-organisation-account.types';

@Injectable()
export class UpdateOrganisationAccountStateService extends TaskStateService<UpdateOrganisationAccountTaskPayload> {
  private stagedPayload: UpdateOrganisationAccountTaskPayload;

  get payload(): UpdateOrganisationAccountTaskPayload {
    return this.store.state.requestTaskItem.requestTask.payload;
  }

  get stagedChanges(): UpdateOrganisationAccountTaskPayload {
    return this.stagedPayload;
  }

  stageForSave(payload: UpdateOrganisationAccountTaskPayload): void {
    this.stagedPayload = { ...payload };
  }

  setPayload(payload: UpdateOrganisationAccountTaskPayload): void {
    this.store.setPayload(payload);
  }
}
