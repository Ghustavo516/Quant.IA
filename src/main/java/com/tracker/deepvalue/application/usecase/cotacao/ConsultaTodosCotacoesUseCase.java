package com.tracker.deepvalue.application.usecase.cotacao;

import com.tracker.deepvalue.domain.model.CotacaoDomain;

import java.util.List;

public interface ConsultaTodosCotacoesUseCase {

    List<CotacaoDomain> consultaTodasCotacoes();
}
