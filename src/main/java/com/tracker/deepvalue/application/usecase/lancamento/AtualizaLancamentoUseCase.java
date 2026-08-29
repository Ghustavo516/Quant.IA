package com.tracker.deepvalue.application.usecase.lancamento;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

public interface AtualizaLancamentoUseCase {

    LancamentoDomain atualiza(Long idLancamento, LancamentoDomain domain);

}
