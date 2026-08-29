package com.tracker.deepvalue.application.usecase.lancamentoRendaFixa;

import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;

public interface AtualizaLancamentoRendaFixaUseCase {

    LancamentoRendaFixaDomain atualizaLancamentoRendaFixa(Long idLancamento, LancamentoRendaFixaDomain domain);
}
