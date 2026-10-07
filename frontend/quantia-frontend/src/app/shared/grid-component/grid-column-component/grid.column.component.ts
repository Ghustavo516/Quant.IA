import {Component, Input} from '@angular/core';

@Component({
  selector: 'grid-column',
  template: '',
  standalone: true
})
export class GridColumnComponent{

  @Input({required: true}) columnName!: string;
  @Input() datafield!: string;
  @Input() actionButtonText?: string;

}
