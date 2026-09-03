package com.quantia.application.usecase.lancamentoRendaFixa;

import com.quantia.domain.model.LancamentoRendaFixaDomain;

public interface AtualizaLancamentoRendaFixaUseCase {

    LancamentoRendaFixaDomain atualizaLancamentoRendaFixa(Long idLancamento, LancamentoRendaFixaDomain domain);
}
