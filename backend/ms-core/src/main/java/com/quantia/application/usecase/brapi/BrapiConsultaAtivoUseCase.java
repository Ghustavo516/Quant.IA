package com.quantia.application.usecase.brapi;

import com.quantia.domain.model.BrapiDomain;

public interface BrapiConsultaAtivoUseCase {

    BrapiDomain executar(String ticket);
}
