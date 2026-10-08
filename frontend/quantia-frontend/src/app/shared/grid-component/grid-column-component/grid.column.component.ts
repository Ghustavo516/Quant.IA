import {Component, Input} from '@angular/core';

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
}
