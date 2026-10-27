import {Component, ContentChildren, EventEmitter, Input, Output, QueryList} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {GridColumnComponent} from './grid-column-component/grid.column.component';
import {GridButtonComponent} from './grid-button-component/grid.button.component';
import {QuantiaPopupComponent} from '../quantia-popup-component/quantia.popup.component';

export interface GridActionEvent {
  row: Record<string, unknown>;
  column: GridColumnComponent;
}

export interface GridRowEvent {
  row: Record<string, unknown>;
  index: number;
}

@Component({
  selector: 'quantia-grid-component',
  templateUrl: "./quantia.grid.component.html",
  imports: [
    FormsModule,
    QuantiaPopupComponent
  ],
  styleUrl: "./quantia.grid.component.scss"
})
export class QuantiaGridComponent {

  @ContentChildren(GridColumnComponent)
  columns!: QueryList<GridColumnComponent>;

  @ContentChildren(GridButtonComponent)
  buttons!: QueryList<GridButtonComponent>;

  @Input() dataSource: any[] = [];

  @Output() dataSourceChange = new EventEmitter<any[]>();

  @Input() title = '';

  @Input() subTitle = '';

  @Input() visibleTitles: boolean = true;

  @Input() visibleEditButton: boolean = false;

  @Input() visibleDeleteButton: boolean = false;

  @Input() visibleAddButton: boolean = false;

  @Output() action = new EventEmitter<GridActionEvent>();

  @Output() addRow = new EventEmitter<void>();

  @Output() deleteRow = new EventEmitter<GridRowEvent>();

  selectedRow: Record<string, unknown> | null = null;
  selectedRowIndex: number | null = null;
  visiblePopup = false;
  isNewElement = false;
  validationMessage = '';

  get visibleColumns(): GridColumnComponent[] {
    return this.columns?.filter(column => column.visibleInTable) ?? [];
  }


  onAction(row: Record<string, unknown>, column: GridColumnComponent): void {
    this.action.emit({row, column});
  }

  onButtonClick(button: GridButtonComponent): void {
    button.onClick.emit();
  }

  onDelete(row: Record<string, unknown>, index: number): void {
    if (index < 0 || index >= this.dataSource.length) {
      return;
    }

    const updatedDataSource = this.dataSource.filter(
      (_, currentIndex) => currentIndex !== index
    );

    this.dataSource = updatedDataSource;
    this.dataSourceChange.emit(updatedDataSource);
    this.deleteRow.emit({ row, index });
  }

  openEdit(row: Record<string, unknown>, index: number): void {
    this.isNewElement = false;
    this.selectedRow = {...row};
    this.selectedRowIndex = index;
    this.validationMessage = '';
    this.visiblePopup = true;
  }

  addNewElement(): void {
    this.isNewElement = true;
    this.selectedRow = this.columns.reduce<Record<string, unknown>>((row, column) => {
      if (!column.actionButtonText) {
        row[column.datafield] = column.options[0]?.value ?? '';
      }

      return row;
    }, {});
    this.selectedRowIndex = null;
    this.validationMessage = '';
    this.visiblePopup = true;
    this.addRow.emit();
  }

  closeEdit(): void {
    this.isNewElement = false;
    this.visiblePopup = false;
    this.selectedRow = null;
    this.selectedRowIndex = null;
    this.validationMessage = '';
  }

  isColumnVisibleInEditor(column: GridColumnComponent): boolean {
    if (!column.visibleWhenField) {
      return true;
    }

    return this.selectedRow?.[column.visibleWhenField] === column.visibleWhenValue;
  }

  saveEdit(): void {
    if (!this.selectedRow) {
      return;
    }

    const missingRequiredField = this.columns.some(column => {
      if (!column.required || !this.isColumnVisibleInEditor(column)) {
        return false;
      }

      const value = this.selectedRow?.[column.datafield];
      return value === null || value === undefined || String(value).trim() === '';
    });

    if (missingRequiredField) {
      this.validationMessage = 'Preencha todos os campos obrigatórios.';
      return;
    }

    this.validationMessage = '';

    let updatedDataSource: Record<string, unknown>[];

    if (this.isNewElement) {
      updatedDataSource = [...this.dataSource, {...this.selectedRow}];
    } else {
      if (this.selectedRowIndex === null || this.selectedRowIndex < 0 || this.selectedRowIndex >= this.dataSource.length) {
        return;
      }

      updatedDataSource = [...this.dataSource];
      updatedDataSource[this.selectedRowIndex] = {...this.selectedRow};
    }

    this.dataSource = updatedDataSource;
    this.dataSourceChange.emit(updatedDataSource);
    this.closeEdit();
  }
}
