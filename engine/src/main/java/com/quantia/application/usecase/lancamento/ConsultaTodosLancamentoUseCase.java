package com.quantia.application.usecase.lancamento;

import com.quantia.domain.model.LancamentoDomain;

import java.util.List;

public interface ConsultaTodosLancamentoUseCase {

    List<LancamentoDomain> consultaTodosLancamentos(Long idCarteira);
}
