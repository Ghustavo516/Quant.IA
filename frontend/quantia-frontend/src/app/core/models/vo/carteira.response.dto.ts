import {AtivoResumoResponseDto} from './ativo-resumo.response.dto';

export interface CarteiraResponseDto {

  id: number;
  idUsuario: number;
  nome: string;
  dataCriacao: string;
  ativos: AtivoResumoResponseDto[];
}
