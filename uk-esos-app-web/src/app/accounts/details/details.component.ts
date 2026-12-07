import { AsyncPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, EventEmitter, Output } from '@angular/core';
import { Router } from '@angular/router';

import { EMPTY, finalize, first, map, switchMap, tap } from 'rxjs';

import { catchBadRequest, ErrorCodes } from '@error/business-errors';
import { OrganisationAccountSummaryComponent } from '@shared/components/organisation-account-summary';
import { PendingButtonDirective } from '@shared/pending-button.directive';
import { ItemLinkPipe } from '@shared/pipes/item-link.pipe';

import { ButtonDirective, InsetTextDirective, WarningTextComponent } from 'govuk-components';

import { RequestItemsService, RequestsService } from 'esos-api';

import { AccountsStore } from '..';

export const UPDATE_IN_PROGRESS_ERROR = 'There is already an account details update in progress';
export const UPDATE_DAILY_LIMIT_ERROR =
  'You have reached the maximum number of updates allowed per day. Try again tomorrow';

@Component({
  selector: 'esos-account-details',
  templateUrl: './details.component.html',
  imports: [
    OrganisationAccountSummaryComponent,
    AsyncPipe,
    ButtonDirective,
    InsetTextDirective,
    PendingButtonDirective,
    WarningTextComponent,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DetailsComponent {
  @Output() readonly startUpdateError = new EventEmitter<string | null>();

  account$ = this.accountsStore.pipe(
    first(),
    map((accounts) => accounts.selectedAccount),
  );

  canStartUpdate$ = this.account$.pipe(map((account) => account?.editable === true));

  private isStartingUpdate = false;

  constructor(
    private readonly accountsStore: AccountsStore,
    private readonly requestsService: RequestsService,
    private readonly requestItemsService: RequestItemsService,
    private readonly itemLinkPipe: ItemLinkPipe,
    private readonly router: Router,
  ) {}

  startUpdate(accountId: number | undefined): void {
    if (this.isStartingUpdate) {
      return;
    }

    this.isStartingUpdate = true;

    this.requestsService
      .getRequestDetailsByAccountId({
        accountId,
        category: 'PERMIT',
        requestTypes: ['ORGANISATION_ACCOUNT_UPDATE'],
        requestStatuses: ['IN_PROGRESS'],
        pageNumber: 0,
        pageSize: 1,
      })
      .pipe(
        first(),
        switchMap(({ total }) => {
          if (total > 0) {
            this.startUpdateError.emit(UPDATE_IN_PROGRESS_ERROR);
            return EMPTY;
          }

          this.startUpdateError.emit(null);
          return this.requestsService
            .processRequestCreateAction(
              {
                requestCreateActionType: 'ORGANISATION_ACCOUNT_UPDATE',
                requestCreateActionPayload: { payloadType: 'EMPTY_PAYLOAD' },
              },
              accountId,
            )
            .pipe(
              switchMap(({ requestId }) => this.requestItemsService.getItemsByRequest(requestId)),
              first(),
              tap(({ items }) => {
                const link = items?.length === 1 ? this.itemLinkPipe.transform(items[0]) : ['/dashboard'];
                this.router.navigate(link).then();
              }),
              catchBadRequest(ErrorCodes.ACCOUNT1012, () => {
                this.startUpdateError.emit(UPDATE_DAILY_LIMIT_ERROR);
                return EMPTY;
              }),
            );
        }),
        finalize(() => {
          this.isStartingUpdate = false;
        }),
      )
      .subscribe();
  }
}
