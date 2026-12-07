import { EnvironmentProviders, makeEnvironmentProviders } from '@angular/core';

import { TaskService } from '@common/forms/services/task.service';
import { TaskApiService } from '@common/forms/services/task-api.service';
import { TaskStateService } from '@common/forms/services/task-state.service';
import { SIDE_EFFECTS } from '@common/forms/side-effects';
import { STEP_FLOW_MANAGERS } from '@common/forms/step-flow/step-flow.providers';
import { ORGANISATION_ACCOUNT_STATE_PROVIDER } from '@shared/providers/organisation-account.state.provider';

import { UpdateOrganisationAccountTaskStateProvider } from './+state/update-organisation-account.state.provider';
import { UpdateOrganisationAccountStateService } from './+state/update-organisation-account-state.service';
import { UpdateOrganisationAccountService } from './services/update-organisation-account.service';
import { UpdateOrganisationAccountApiService } from './services/update-organisation-account-api.service';
import { UpdateOrganisationAccountSubmitStepFlowManager } from './submit';
import { OrganisationDetailsSideEffect } from './subtasks/organisation-details/organisation-details-side-effect';
import { OrganisationDetailsStepFlowManager } from './subtasks/organisation-details/organisation-details-step-flow-manager';

export function provideUpdateOrganisationAccountTaskServices(): EnvironmentProviders {
  return makeEnvironmentProviders([
    UpdateOrganisationAccountApiService,
    UpdateOrganisationAccountService,
    { provide: TaskStateService, useClass: UpdateOrganisationAccountStateService },
    { provide: TaskApiService, useExisting: UpdateOrganisationAccountApiService },
    { provide: TaskService, useExisting: UpdateOrganisationAccountService },
    { provide: ORGANISATION_ACCOUNT_STATE_PROVIDER, useClass: UpdateOrganisationAccountTaskStateProvider },
  ]);
}

export function provideUpdateOrganisationAccountSideEffects(): EnvironmentProviders {
  return makeEnvironmentProviders([{ provide: SIDE_EFFECTS, multi: true, useClass: OrganisationDetailsSideEffect }]);
}

export function provideUpdateOrganisationAccountStepFlowManagers(): EnvironmentProviders {
  return makeEnvironmentProviders([
    { provide: STEP_FLOW_MANAGERS, multi: true, useClass: OrganisationDetailsStepFlowManager },
    { provide: STEP_FLOW_MANAGERS, multi: true, useClass: UpdateOrganisationAccountSubmitStepFlowManager },
  ]);
}
