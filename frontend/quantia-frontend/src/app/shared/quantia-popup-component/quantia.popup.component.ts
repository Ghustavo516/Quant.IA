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

  @Input() closeTitleButton:string = "Cancelar";

  @Input() saveTitleButton: string = "Salvar";

  @Output() closeChange = new EventEmitter<boolean>();

  @Output() saveChange = new EventEmitter<void>();

  close(): void {
    this.visible = false;
    this.closeChange.emit(false);
  }

  save(): void{
    this.visible = false;
    this.saveChange.emit();
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.visible) {
      this.close();
    }
  }
}
