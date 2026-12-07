import { NgIf } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { GovukPaginationBlock } from './pagination-block.interface';

@Component({
  standalone: true,
  selector: 'govuk-pagination-block',
  templateUrl: './pagination-block.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterLink, NgIf],
})
export class PaginationBlockComponent {
  @Input() previous: GovukPaginationBlock;
  @Input() next: GovukPaginationBlock;
}
