import { requestActionQuery, RequestActionStore } from '@common/request-action/+state';
import { RequestActionPageContentFactory } from '@common/request-action/request-action.types';
import { ItemActionHeaderPipe } from '@shared/pipes/item-action-header.pipe';

import { OrganisationAccountUpdateCompletedComponent, OrganisationAccountUpdateDecisionComponent } from './components';

export const organisationAccountUpdateCompletedContent: RequestActionPageContentFactory = (injector) => {
  const pipe = new ItemActionHeaderPipe();
  const action = injector.get(RequestActionStore).select(requestActionQuery.selectAction)();

  return {
    header: pipe.transform(action),
    component: OrganisationAccountUpdateCompletedComponent,
  };
};

export const organisationAccountUpdateDecisionContent: RequestActionPageContentFactory = (injector) => {
  const pipe = new ItemActionHeaderPipe();
  const action = injector.get(RequestActionStore).select(requestActionQuery.selectAction)();

  return {
    header: pipe.transform(action),
    component: OrganisationAccountUpdateDecisionComponent,
  };
};
