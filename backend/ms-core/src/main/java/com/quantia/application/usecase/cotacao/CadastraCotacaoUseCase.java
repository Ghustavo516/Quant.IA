package com.quantia.application.usecase.cotacao;

import com.quantia.domain.model.CotacaoDomain;

public interface CadastraCotacaoUseCase {

    CotacaoDomain cadastraCotacao(Long idAtivo, CotacaoDomain domain);
}
