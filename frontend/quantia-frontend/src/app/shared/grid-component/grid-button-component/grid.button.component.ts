import {Component, EventEmitter, Input, Output} from '@angular/core';

@Component({
  selector: 'grid-button',
  template: '',
  standalone: true
})
export class GridButtonComponent{

  @Input() visible = true;

  @Input({required: true}) text!: string;

  @Output() onClick = new EventEmitter<void>();
}
