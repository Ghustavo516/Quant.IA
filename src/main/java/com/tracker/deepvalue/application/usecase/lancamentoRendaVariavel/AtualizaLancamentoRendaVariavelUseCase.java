package com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel;

import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public interface AtualizaLancamentoRendaVariavelUseCase {

    LancamentoVariavelDomain atualizaLancamentoRendaVariavel(Long idLancamento, LancamentoVariavelDomain domain);
}
