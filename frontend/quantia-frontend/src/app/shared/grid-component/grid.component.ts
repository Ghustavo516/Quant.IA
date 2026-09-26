import {Component, Input} from '@angular/core';

@Component({
  selector: 'grid-component',
  templateUrl: "./grid.component.html",
  styleUrl: "./grid.component.scss"
})
export class GridComponent{

  @Input() assets: any[] = [];

  @Input() title: string  | undefined;

  @Input() subTitle: string  | undefined;


  //adicionar os outros inputbind e outputbind para finalizar o component de grid

}
