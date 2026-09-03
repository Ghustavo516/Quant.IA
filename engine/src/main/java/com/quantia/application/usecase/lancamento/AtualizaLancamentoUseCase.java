package com.quantia.application.usecase.lancamento;

import com.quantia.domain.model.LancamentoDomain;

public interface AtualizaLancamentoUseCase {

    LancamentoDomain atualiza(Long idLancamento, LancamentoDomain domain);

}
