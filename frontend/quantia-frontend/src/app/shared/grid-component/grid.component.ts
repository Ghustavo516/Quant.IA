import {Component, ContentChildren, EventEmitter, Input, Output, QueryList,} from '@angular/core';
import {GridColumnComponent} from './grid-column-component/grid.column.component';

export interface GridActionEvent {
  row: Record<string, unknown>;
  column: GridColumnComponent;
}

@Component({
  selector: 'grid-component',
  templateUrl: "./grid.component.html",
  styleUrl: "./grid.component.scss"
})
export class GridComponent{

  @Input() dataSource: Record<string, unknown>[] = [];

  @Input() title = '';

  @Input() subTitle = '';

  @Output() action = new EventEmitter<GridActionEvent>();

  @ContentChildren(GridColumnComponent)
  columns!: QueryList<GridColumnComponent>;

  onAction(row: Record<string, unknown>, column: GridColumnComponent): void {
    this.action.emit({row, column});
  }
}
