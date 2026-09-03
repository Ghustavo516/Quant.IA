package com.quantia.application.usecase.lancamento;

import com.quantia.domain.model.LancamentoDomain;

public interface CadastraLancamentoUseCase {

    LancamentoDomain cadastra(Long idCarteira, LancamentoDomain domain);
}
