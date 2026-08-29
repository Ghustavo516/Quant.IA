package com.tracker.deepvalue.application.usecase.lancamento;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

public interface CadastraLancamentoUseCase {

    LancamentoDomain cadastra(Long idCarteira, LancamentoDomain domain);
}
