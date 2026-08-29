package com.tracker.deepvalue.application.usecase.lancamentoRendaFixa;

import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;

public interface CadastraLancamentoRendaFixaUseCase {

    LancamentoRendaFixaDomain cadastraLancamentoRendaFixa(Long idCarteira, LancamentoRendaFixaDomain domain);
}
