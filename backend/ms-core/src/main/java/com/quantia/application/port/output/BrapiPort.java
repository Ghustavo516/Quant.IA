package com.quantia.application.port.output;

import com.quantia.domain.model.BrapiDomain;
import com.quantia.domain.model.AtivoEncontradoDomain;

import java.util.List;

public interface BrapiPort {

    BrapiDomain consultaByAtivo(String ativo);

    List<AtivoEncontradoDomain> buscarAtivos(String termo);
}
