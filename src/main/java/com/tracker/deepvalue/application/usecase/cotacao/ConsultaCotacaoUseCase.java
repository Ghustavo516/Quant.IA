package com.tracker.deepvalue.application.usecase.cotacao;

import com.tracker.deepvalue.domain.model.CotacaoDomain;

public interface ConsultaCotacaoUseCase {

    CotacaoDomain consultaCotacao(Long id);
}
