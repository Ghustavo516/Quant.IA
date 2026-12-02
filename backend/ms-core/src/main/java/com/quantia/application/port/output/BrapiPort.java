package com.quantia.application.port.output;

import com.quantia.domain.model.BrapiDomain;

public interface BrapiPort {

    BrapiDomain consultaByAtivo(String ativo);
}
