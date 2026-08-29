package com.tracker.deepvalue.application.usecase.lancamento;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

import java.util.List;

public interface ConsultaTodosLancamentoUseCase {

    List<LancamentoDomain> consultaTodosLancamentos(Long idCarteira);
}
