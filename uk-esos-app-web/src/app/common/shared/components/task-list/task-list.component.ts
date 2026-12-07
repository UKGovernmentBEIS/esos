import { NgForOf } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

import { TaskSection } from '@common/shared/model/task-list';

import { TaskSectionComponent } from '../task-section';

@Component({
  selector: 'esos-task-list',
  templateUrl: './task-list.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [TaskSectionComponent, NgForOf],
})
export class TaskListComponent {
  @Input() sections: TaskSection[];
}
