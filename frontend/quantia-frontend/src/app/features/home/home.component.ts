import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { QuantiaMenuComponent } from '../../shared/quantia-menu-component/quantia-menu-component';
import {QuantiaGridComponent} from '../../shared/quantia-grid-component/quantia.grid.component';
import {GridColumnComponent} from '../../shared/quantia-grid-component/grid-column-component/grid.column.component';
import {GridButtonComponent} from '../../shared/quantia-grid-component/grid-button-component/grid.button.component';
import {QuantiaPopupComponent} from '../../shared/quantia-popup-component/quantia.popup.component';

@Component({
  selector: 'home-component',
  imports: [QuantiaMenuComponent, RouterLink, QuantiaGridComponent, GridColumnComponent, GridButtonComponent, QuantiaPopupComponent],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
  standalone: true,
})
export class HomeComponent {

  protected readonly today = new Intl.DateTimeFormat('pt-BR', {
    weekday: 'long', day: '2-digit', month: 'long',
  }).format(new Date());

  protected readonly allocations = [
    { name: 'Renda variável', value: 'R$ 58.824,36', percent: 46, color: '#60d394' },
    { name: 'Renda fixa', value: 'R$ 41.104,26', percent: 32, color: '#4789e8' },
    { name: 'Fundos', value: 'R$ 19.267,62', percent: 15, color: '#b481e7' },
    { name: 'Criptoativos', value: 'R$ 9.254,56', percent: 7, color: '#e9b65d' },
  ];

  protected assets: Record<string, unknown>[] = [
    { ticker: 'PETR4', name: 'Petrobras PN', tag: 'PE', amount: '120 cotas', price: 'R$ 4.582,80', change: '+2,18%', up: true },
    { ticker: 'ITUB4', name: 'Itaú Unibanco PN', tag: 'IT', amount: '95 cotas', price: 'R$ 3.306,95', change: '+1,04%', up: true },
    { ticker: 'IVVB11', name: 'iShares S&P 500', tag: 'IV', amount: '32 cotas', price: 'R$ 10.880,00', change: '+0,76%', up: true },
    { ticker: 'HGLG11', name: 'CSHG Logística', tag: 'HG', amount: '28 cotas', price: 'R$ 4.498,20', change: '-0,32%', up: false },
    { ticker: 'HGLG11', name: 'CSHG Logística', tag: 'HG', amount: '28 cotas', price: 'R$ 4.498,20', change: '-0,32%', up: false },
    { ticker: 'HGLG11', name: 'CSHG Logística', tag: 'HG', amount: '28 cotas', price: 'R$ 4.498,20', change: '-0,32%', up: false },
    { ticker: 'HGLG11', name: 'CSHG Logística', tag: 'HG', amount: '28 cotas', price: 'R$ 4.498,20', change: '-0,32%', up: false },{ ticker: 'HGLG11', name: 'CSHG Logística', tag: 'HG', amount: '28 cotas', price: 'R$ 4.498,20', change: '-0,32%', up: false },
    { ticker: 'HGLG11', name: 'CSHG Logística', tag: 'HG', amount: '28 cotas', price: 'R$ 4.498,20', change: '-0,32%', up: false },
  ];


  teste: boolean = false
  visualizarCarteira(){
    console.log('zasdsadsdasda');
    this.teste = true;
  }
}
