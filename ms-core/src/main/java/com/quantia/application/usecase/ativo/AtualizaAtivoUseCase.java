package com.quantia.application.usecase.ativo;

import com.quantia.domain.model.AtivoDomain;

public interface AtualizaAtivoUseCase {

    AtivoDomain atualiza(Long idAtivo, AtivoDomain domain);
}
