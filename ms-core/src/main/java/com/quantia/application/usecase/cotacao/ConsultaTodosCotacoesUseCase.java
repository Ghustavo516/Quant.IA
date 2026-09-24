package com.quantia.application.usecase.cotacao;

import com.quantia.domain.model.CotacaoDomain;

import java.util.List;

public interface ConsultaTodosCotacoesUseCase {

    List<CotacaoDomain> consultaTodasCotacoes(Long idAtivo);
}
