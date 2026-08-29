package com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel;

import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public interface CadastraLancamentoRendaVariavelUseCase {

    LancamentoVariavelDomain cadastraLancamentoRendaVariavel(Long idCarteira, LancamentoVariavelDomain domain);
}
