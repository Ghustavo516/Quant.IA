import {Component, EventEmitter, HostListener, Input, Output} from '@angular/core';

@Component({
  selector: 'quantia-popup-component',
  templateUrl: "./quantia.popup.component.html",
  styleUrl: "./quantia.popup.component.scss",
  standalone: true
})
export class QuantiaPopupComponent {

  @Input() visible = false;

  @Input() title!: string;

  @Input() width!: number;

  @Input() height!: number;

  @Output() closed = new EventEmitter<void>();

  close(): void {
    this.visible = false;
    this.closed.emit();
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.visible) {
      this.close();
    }
  }
}
