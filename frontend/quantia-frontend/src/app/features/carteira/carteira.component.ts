import {Component, OnInit} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {AtivoResumoResponseDto} from '../../core/models/vo/ativo-resumo.response.dto';
import {CarteiraResponseDto} from '../../core/models/vo/carteira.response.dto';
import {CarteiraService} from '../../core/services/carteira.service';
import {QuantiaMenuComponent} from '../../shared/quantia-menu-component/quantia-menu-component';

@Component({
  selector: 'carteira-component',
  templateUrl: './carteira.component.html',
  styleUrl: './carteira.component.scss',
  imports: [FormsModule, QuantiaMenuComponent],
  standalone: true,
})
export class CarteiraComponent implements OnInit {

  protected carteiras: CarteiraResponseDto[] = [];
  protected selectedCarteiraId: number | null = null;
  protected loading = true;
  protected creating = false;
  protected showCreateDialog = false;
  protected newCarteiraName = '';
  protected errorMessage = '';

  private readonly currencyFormatter = new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  });

  constructor(private carteiraService: CarteiraService) {

  }

  ngOnInit(): void {
    this.loadCarteiras();
  }

  protected get selectedCarteira(): CarteiraResponseDto | null {
    return this.carteiras.find((carteira) => carteira.id === this.selectedCarteiraId) ?? null;
  }

  protected selectCarteira(carteiraId: number): void {
    this.selectedCarteiraId = carteiraId;
  }

  protected openCreateDialog(): void {
    this.newCarteiraName = '';
    this.errorMessage = '';
    this.showCreateDialog = true;
  }

  protected closeCreateDialog(): void {
    if (!this.creating) {
      this.showCreateDialog = false;
    }
  }

  protected createCarteira(): void {
    const nome = this.newCarteiraName.trim();
    if (!nome || this.creating) {
      return;
    }

    this.creating = true;
    this.errorMessage = '';
    this.carteiraService.create({nome, ativos: []}).subscribe({
      next: (carteira) => {
        this.carteiras = [...this.carteiras, carteira];
        this.selectedCarteiraId = carteira.id;
        this.showCreateDialog = false;
        this.creating = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível criar a carteira. Tente novamente.';
        this.creating = false;
      },
    });
  }

  protected deleteSelectedCarteira(): void {
    const carteira = this.selectedCarteira;
    if (!carteira || !window.confirm(`Deseja realmente excluir a carteira “${carteira.nome}”?`)) {
      return;
    }

    this.carteiraService.delete(carteira.id).subscribe({
      next: () => {
        this.carteiras = this.carteiras.filter((item) => item.id !== carteira.id);
        this.selectedCarteiraId = this.carteiras[0]?.id ?? null;
      },
      error: () => {
        this.errorMessage = 'Não foi possível excluir a carteira. Tente novamente.';
      },
    });
  }

  protected formatCurrency(value?: number): string {
    return this.currencyFormatter.format(value ?? 0);
  }

  protected monitoredValue(carteira: CarteiraResponseDto): number {
    return carteira.ativos.reduce((total, ativo) => total + (ativo.precoAtual ?? 0), 0);
  }

  protected assetCode(ativo: AtivoResumoResponseDto): string {
    return ativo.codigo || ativo.nome.slice(0, 3).toUpperCase();
  }

  protected categoryLabel(ativo: AtivoResumoResponseDto): string {
    return ativo.categoriaEnum === 'RENDA_FIXA' ? 'Renda fixa' : 'Renda variável';
  }

  private loadCarteiras(): void {
    this.loading = true;
    this.errorMessage = '';
    this.carteiraService.list().subscribe({
      next: (carteiras) => {
        this.carteiras = carteiras;
        this.selectedCarteiraId = carteiras[0]?.id ?? null;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar suas carteiras.';
        this.loading = false;
      },
    });
  }
}
