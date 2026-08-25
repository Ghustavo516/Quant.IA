package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.CotacaoDomain;

public interface CotacaoDomainService {

    CotacaoDomain getId(Long id);

    CotacaoDomain save(CotacaoDomain domain);

    void delete(CotacaoDomain domain);
}
