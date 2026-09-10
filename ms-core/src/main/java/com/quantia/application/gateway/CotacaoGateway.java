package com.quantia.application.gateway;

import com.quantia.domain.model.CotacaoDomain;

import java.util.List;
import java.util.Optional;

public interface CotacaoGateway {

    Optional<CotacaoDomain> getId(Long id);

    List<CotacaoDomain> getAll();

    CotacaoDomain saveOrUpdate(CotacaoDomain domain);

    void delete(CotacaoDomain domain);
}
