import { ChangeDetectionStrategy, Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { BaseSuccessComponent } from '@shared/base-success/base-success.component';

import { LinkDirective, PanelComponent } from 'govuk-components';

@Component({
  selector: 'esos-update-organisation-account-review-submitted',
  templateUrl: './update-organisation-account-review-submitted.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [LinkDirective, PanelComponent, RouterLink],
})
export class UpdateOrganisationAccountReviewSubmittedComponent extends BaseSuccessComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);

  protected isAccepted = false;

  override ngOnInit(): void {
    super.ngOnInit();
    this.isAccepted = this.route.snapshot.queryParamMap.get('isAccepted') === 'true';
  }
}
