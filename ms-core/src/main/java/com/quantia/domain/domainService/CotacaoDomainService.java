package com.quantia.domain.domainService;

import com.quantia.domain.model.CotacaoDomain;

import java.util.List;

public interface CotacaoDomainService {

    CotacaoDomain getId(Long id);

    List<CotacaoDomain> getAllByAtivoId(Long idAtivo);

    CotacaoDomain save(CotacaoDomain domain);

    void delete(CotacaoDomain domain);
}
