package com.tracker.deepvalue.application.usecase.lancamento;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

public interface ConsultaLancamentoUseCase {

    LancamentoDomain consultaLancamento(Long id);
}
