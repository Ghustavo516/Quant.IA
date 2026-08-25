package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

public interface LancamentoDomainService {

    LancamentoDomain getId(Long id);

    void delete(LancamentoDomain domain);
}
