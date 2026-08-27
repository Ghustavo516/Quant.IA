package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.CotacaoDomain;

import java.util.List;

public interface CotacaoDomainService {

    CotacaoDomain getId(Long id);

    List<CotacaoDomain> getAll();

    CotacaoDomain save(CotacaoDomain domain);

    void delete(CotacaoDomain domain);
}
