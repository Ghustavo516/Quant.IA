import {CategoriaAtivoEnum} from '../enum/categoria-ativo.enum';
import {TipoVariavelEnum} from '../enum/tipo.variavel.enum';
import {TipoRendaFixaEnum} from '../enum/tipo-renda-fixa.enum';
import {IndexadorEnum} from '../enum/indexador.enum';

export interface AtivoRequestDTO{

   idCarteira: number;

   nome: string;

   precoAtual?: number;

   categoriaEnum: CategoriaAtivoEnum;

   codigo?: string;

  tipoVariavelEnum?: TipoVariavelEnum;

  setor?: string;

  //Renda Fixa
  tipoRendaFixaEnum?: TipoRendaFixaEnum;

  indexadorEnum?: IndexadorEnum;

  taxaContratada?: number;

  dataVencimento?: string;
}
