package com.quantia.application.usecase.brapi;

import com.quantia.domain.model.BrapiDomain;

public interface BrapiConsultaAtivoUseCase {

    BrapiDomain consulta(String ticket);
}
