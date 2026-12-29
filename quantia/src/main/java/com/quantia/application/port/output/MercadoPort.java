package com.quantia.application.port.output;

import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.FechamentoDomain;

import java.time.LocalDate;
import java.util.List;

public interface MercadoPort {

    CotacaoDomain consultarAtivo(String ativo);

    List<AtivoEncontradoDomain> buscarAtivos(String termo);

    default FechamentoDomain consultarFechamento(String ativo, LocalDate data) {
        return null;
    }
}
