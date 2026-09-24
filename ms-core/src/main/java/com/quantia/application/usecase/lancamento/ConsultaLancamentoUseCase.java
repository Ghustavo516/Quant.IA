package com.quantia.application.usecase.lancamento;

import com.quantia.domain.model.LancamentoDomain;

public interface ConsultaLancamentoUseCase {

    LancamentoDomain consultaLancamento(Long idLancamento);
}
