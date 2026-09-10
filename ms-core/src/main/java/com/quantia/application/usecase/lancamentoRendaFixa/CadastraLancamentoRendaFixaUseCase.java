package com.quantia.application.usecase.lancamentoRendaFixa;

import com.quantia.domain.model.LancamentoRendaFixaDomain;

public interface CadastraLancamentoRendaFixaUseCase {

    LancamentoRendaFixaDomain cadastraLancamentoRendaFixa(Long idCarteira, LancamentoRendaFixaDomain domain);
}
