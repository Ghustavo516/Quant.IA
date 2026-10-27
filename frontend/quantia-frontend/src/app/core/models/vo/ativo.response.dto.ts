import {CategoriaEnum} from '../enum/categoria.enum';
import {TipoVariavelEnum} from '../enum/tipo.variavel.enum';
import {TipoRendaFixaEnum} from '../enum/tipo-renda-fixa.enum';
import {IndexadorEnum} from '../enum/indexador.enum';

export interface AtivoResponseDto{

   id: number;

   idCarteira: number;

   nome: string;

   precoAtual: number;

   categoriaEnum: CategoriaEnum;

   codigo: string;

  tipoVariavelEnum: TipoVariavelEnum;

  setor: string;

  //Renda Fixa
  tipoRendaFixaEnum: TipoRendaFixaEnum;

  indexadorEnum: IndexadorEnum;

  taxaContratada: number;

  dataVencimento: Date;
}
