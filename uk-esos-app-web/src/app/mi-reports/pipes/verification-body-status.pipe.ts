import { Pipe, PipeTransform } from '@angular/core';

import { VerificationBodyDTO } from 'esos-api';

@Pipe({
  name: 'verificationBodyStatus',
  standalone: false,
})
export class VerificationBodyStatusPipe implements PipeTransform {
  transform(status?: VerificationBodyDTO['status']): string {
    if (!status) {
      return null;
    }

    switch (status) {
      case 'ACTIVE':
        return 'Active';
      case 'PENDING':
        return 'Pending';
      case 'DISABLED':
        return 'Disabled';
      default:
        return null;
    }
  }
}
