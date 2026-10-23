import {AtivoCarteiraRequestDto} from './ativo-carteira.request.dto';

export interface CarteiraRequestDto {

  nome: string;
  ativos?: AtivoCarteiraRequestDto[];
}
