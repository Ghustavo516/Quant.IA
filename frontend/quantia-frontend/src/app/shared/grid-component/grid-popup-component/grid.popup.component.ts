import {Component, EventEmitter, HostListener, Input, Output} from '@angular/core';

@Component({
  selector: 'grid-popup-component',
  templateUrl: "./grid.popup.component.html",
  styleUrl: "./grid.popup.component.scss",
  standalone: true
})
export class GridPopupComponent{
  @Input() visible = false;

  @Input() title!: string;

  @Output() closed = new EventEmitter<void>();

  close(): void {
    this.closed.emit();
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.visible) {
      this.close();
    }
  }
}
