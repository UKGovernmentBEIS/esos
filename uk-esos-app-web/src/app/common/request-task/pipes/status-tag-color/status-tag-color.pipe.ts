import { Pipe, PipeTransform } from '@angular/core';

import { TaskItemStatus } from '@tasks/task-item-status';

import { TagColor } from 'govuk-components';

@Pipe({
  name: 'statusTagColor',
  pure: true,
  standalone: true,
})
export class StatusTagColorPipe implements PipeTransform {
  transform(status: string): TagColor {
    switch (status) {
      case TaskItemStatus.CANNOT_START_YET:
      case TaskItemStatus.TERMINATED:
      case TaskItemStatus.CLOSED:
        return 'grey';
      case TaskItemStatus.COMPLETED:
      case TaskItemStatus.APPROVED:
        return 'green';
      case TaskItemStatus.REJECTED:
      case TaskItemStatus.DISCONTINUED:
        return 'red';
      case TaskItemStatus.IN_PROGRESS:
        return 'light-blue';
      case TaskItemStatus.NOT_STARTED:
        return 'blue';
      case TaskItemStatus.WITHDRAWN:
        return 'yellow';
      case TaskItemStatus.CANCELLED:
        return 'orange';
      default:
        return null;
    }
  }
}
