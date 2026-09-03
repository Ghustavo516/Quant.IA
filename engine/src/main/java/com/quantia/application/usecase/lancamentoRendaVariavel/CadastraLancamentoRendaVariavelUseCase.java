package com.quantia.application.usecase.lancamentoRendaVariavel;

import com.quantia.domain.model.LancamentoVariavelDomain;

public interface CadastraLancamentoRendaVariavelUseCase {

    LancamentoVariavelDomain cadastraLancamentoRendaVariavel(Long idCarteira, LancamentoVariavelDomain domain);
}
