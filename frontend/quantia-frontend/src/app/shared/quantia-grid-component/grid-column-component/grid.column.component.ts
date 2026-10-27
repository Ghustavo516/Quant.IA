import {Component, Input} from '@angular/core';

export interface GridColumnOption {
  label: string;
  value: string;
}

@Component({
  selector: 'grid-column',
  template: '',
  standalone: true
})
export class GridColumnComponent{

  @Input({required: true}) columnName!: string;

  @Input({required: true}) datafield!: string;

  @Input() actionButtonText?: string;

  @Input() editable = true;

  @Input() type: string = 'text';

  @Input() options: GridColumnOption[] = [];

  @Input() required = false;

  @Input() visibleInTable = true;

  @Input() visibleWhenField?: string;

  @Input() visibleWhenValue?: string;
}
