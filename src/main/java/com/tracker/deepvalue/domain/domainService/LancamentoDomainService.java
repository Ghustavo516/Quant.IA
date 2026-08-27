package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

import java.util.List;

public interface LancamentoDomainService {

    LancamentoDomain getId(Long id);

    List<LancamentoDomain> getAll();

    void delete(LancamentoDomain domain);
}
