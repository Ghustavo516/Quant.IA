package com.quantia.application.usecase.lancamentoRendaVariavel;

import com.quantia.domain.model.LancamentoVariavelDomain;

public interface AtualizaLancamentoRendaVariavelUseCase {

    LancamentoVariavelDomain atualizaLancamentoRendaVariavel(Long idLancamento, LancamentoVariavelDomain domain);
}
