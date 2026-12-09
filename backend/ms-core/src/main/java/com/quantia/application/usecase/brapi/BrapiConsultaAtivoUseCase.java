package com.quantia.application.usecase.brapi;

import com.quantia.domain.model.BrapiDomain;
import com.quantia.domain.model.AtivoEncontradoDomain;

import java.util.List;

public interface BrapiConsultaAtivoUseCase {

    BrapiDomain consulta(String ticket);

    List<AtivoEncontradoDomain> buscarAtivos(String termo);
}
