package com.quantia.application.usecase.cotacao;

import com.quantia.domain.model.CotacaoDomain;

public interface ConsultaCotacaoUseCase {

    CotacaoDomain consultaCotacao(Long id);
}
