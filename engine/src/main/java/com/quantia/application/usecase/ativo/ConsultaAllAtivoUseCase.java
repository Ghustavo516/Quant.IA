package com.quantia.application.usecase.ativo;

import com.quantia.domain.model.AtivoDomain;

import java.util.List;

public interface ConsultaAllAtivoUseCase {

    List<AtivoDomain> consultaAllAtivos();
}
