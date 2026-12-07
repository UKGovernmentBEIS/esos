import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { PendingButtonDirective } from '@shared/pending-button.directive';
import { UpdateOrganisationAccountReviewSubmitDecisionService } from '@tasks/update-organisation-account-review/services/update-organisation-account-review-submit-decision.service';
import { UPDATE_ORGANISATION_ACCOUNT_REVIEW_ROUTE_PATH } from '@tasks/update-organisation-account-review/update-organisation-account-review-task-content';

import {
  ButtonDirective,
  ConditionalContentDirective,
  GovukValidators,
  RadioComponent,
  RadioOptionComponent,
  TextareaComponent,
} from 'govuk-components';

@Component({
  selector: 'esos-update-organisation-account-review-decision',
  templateUrl: './update-organisation-account-review-decision.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ButtonDirective,
    ConditionalContentDirective,
    PendingButtonDirective,
    RadioComponent,
    RadioOptionComponent,
    ReactiveFormsModule,
    TextareaComponent,
  ],
})
export class UpdateOrganisationAccountReviewDecisionComponent {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(UntypedFormBuilder);
  private readonly service = inject(UpdateOrganisationAccountReviewSubmitDecisionService);

  decisionForm: UntypedFormGroup = this.fb.group({
    isAccepted: [null, GovukValidators.required('You need to approve or reject the application')],
    acceptanceReason: [
      null,
      [
        GovukValidators.required('Explain why you are approving this application'),
        GovukValidators.maxLength(10000, 'Enter up to 10000 characters'),
      ],
    ],
    rejectionReason: [
      null,
      [
        GovukValidators.required('Enter the reason for rejection'),
        GovukValidators.maxLength(10000, 'Enter up to 10000 characters'),
      ],
    ],
  });

  onSubmit(): void {
    if (!this.decisionForm.valid) {
      return;
    }
    const isAccepted = this.decisionForm.get('isAccepted').value;
    const reason = this.decisionForm.get(isAccepted ? 'acceptanceReason' : 'rejectionReason').value;

    this.service.submitDecision(isAccepted, reason).subscribe({
      next: () => {
        this.router.navigate([`${UPDATE_ORGANISATION_ACCOUNT_REVIEW_ROUTE_PATH}/submitted`], {
          relativeTo: this.route,
          queryParams: { isAccepted },
        });
      },
    });
  }
}
