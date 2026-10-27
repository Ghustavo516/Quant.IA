import {Component, OnInit, signal} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {AtivoResumoResponseDto} from '../../core/models/vo/ativo-resumo.response.dto';
import {CarteiraResponseDto} from '../../core/models/vo/carteira.response.dto';
import {CarteiraService} from '../../core/services/carteira.service';
import {QuantiaMenuComponent} from '../../shared/quantia-menu-component/quantia-menu-component';
import {QuantiaGridComponent} from '../../shared/quantia-grid-component/quantia.grid.component';
import {GridColumnComponent} from '../../shared/quantia-grid-component/grid-column-component/grid.column.component';
import {AtivoService} from '../../core/services/ativo.service';
import {AtivoRequestDTO} from '../../core/models/vo/ativo.request.dto';
import {forkJoin} from 'rxjs';
import {CategoriaAtivoEnum} from '../../core/models/enum/categoria-ativo.enum';
import {TipoVariavelEnum} from '../../core/models/enum/tipo-variavel.enum';
import {TipoRendaFixaEnum} from '../../core/models/enum/tipo-renda-fixa.enum';
import {IndexadorEnum} from '../../core/models/enum/indexador.enum';
import {HttpErrorResponse} from '@angular/common/http';

@Component({
  selector: 'carteira-component',
  templateUrl: './carteira.component.html',
  styleUrl: './carteira.component.scss',
  imports: [FormsModule, QuantiaMenuComponent, QuantiaGridComponent, GridColumnComponent],
  standalone: true,
})
export class CarteiraComponent implements OnInit {

  protected carteiras: CarteiraResponseDto[] = [];
  protected selectedCarteiraId: number | null = null;
  protected loading = signal(false);
  protected creating = false;
  protected showCreateDialog = false;
  protected newCarteiraName = '';
  protected errorMessage = '';
  protected readonly categoriaOptions = [
    {label: 'Renda variável', value: CategoriaAtivoEnum.VARIAVEL},
    {label: 'Renda fixa', value: CategoriaAtivoEnum.RENDA_FIXA},
  ];
  protected readonly tipoVariavelOptions = Object.values(TipoVariavelEnum).map(value => ({label: value, value}));
  protected readonly tipoRendaFixaOptions = Object.values(TipoRendaFixaEnum).map(value => ({label: value, value}));
  protected readonly indexadorOptions = Object.values(IndexadorEnum).map(value => ({label: value, value}));
  protected readonly CategoriaAtivoEnum = CategoriaAtivoEnum;

  private readonly currencyFormatter = new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  });

  constructor(private carteiraService: CarteiraService,
              private ativoService: AtivoService) {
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
    this.loading = signal(true);
    this.errorMessage = '';
    this.carteiraService.list().subscribe({
      next: (carteiras: CarteiraResponseDto[]) => {
        this.carteiras = carteiras;
        this.selectedCarteiraId = carteiras[0]?.id ?? null;
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar suas carteiras.';
        this.loading.set(false);
      },
    });
  }

  ativosChange(event: AtivoResumoResponseDto[]): void {
    if (this.selectedCarteiraId === null) {
      return;
    }

    const ativosAnteriores =
      this.carteiras.find(c => c.id === this.selectedCarteiraId)?.ativos ?? [];

    const ativo = event.filter(ativoAtual => {
      const ativoAnterior = ativosAnteriores.find(
        anterior => anterior.id === ativoAtual.id
      );

      return !ativoAnterior ||
        ativoAnterior.codigo !== ativoAtual.codigo ||
        ativoAnterior.nome !== ativoAtual.nome ||
        ativoAnterior.precoAtual !== ativoAtual.precoAtual ||
        ativoAnterior.categoriaEnum !== ativoAtual.categoriaEnum ||
        ativoAnterior.tipoVariavelEnum !== ativoAtual.tipoVariavelEnum ||
        ativoAnterior.tipoRendaFixaEnum !== ativoAtual.tipoRendaFixaEnum ||
        ativoAnterior.setor !== ativoAtual.setor ||
        ativoAnterior.indexadorEnum !== ativoAtual.indexadorEnum ||
        ativoAnterior.taxaContratada !== ativoAtual.taxaContratada ||
        ativoAnterior.dataVencimento !== ativoAtual.dataVencimento;
    });

    if (ativo.length === 0) {
      return;
    }

    this.loading.set(true);
    this.errorMessage = '';

    const requisicoes = ativo.map(ativo => {
      const request: AtivoRequestDTO = {
        idCarteira: this.selectedCarteiraId!,
        nome: ativo.nome,
        precoAtual: ativo.precoAtual,
        categoriaEnum: ativo.categoriaEnum,
        codigo: ativo.codigo,
        tipoVariavelEnum: ativo.tipoVariavelEnum,
        setor: ativo.setor,
        tipoRendaFixaEnum: ativo.tipoRendaFixaEnum,
        indexadorEnum: ativo.indexadorEnum,
        taxaContratada: ativo.taxaContratada,
        dataVencimento: ativo.dataVencimento,
      };

      return ativo.id ? this.ativoService.update(ativo.id, request) : this.ativoService.create(request);
    });

    forkJoin(requisicoes).subscribe({
      next: () => this.loadCarteiras(),
      error: (error: HttpErrorResponse) => {
        this.errorMessage = error.error?.detail ?? 'Não foi possível salvar os ativos da carteira. Tente novamente.';
        this.loading.set(false);
      },
    });
  }

  protected readonly console = console;
}
