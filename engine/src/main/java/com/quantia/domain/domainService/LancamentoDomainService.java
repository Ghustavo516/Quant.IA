package com.quantia.domain.domainService;

import com.quantia.domain.model.LancamentoDomain;

import java.util.List;

public interface LancamentoDomainService {

    LancamentoDomain getId(Long id);

    List<LancamentoDomain> getAll();

    void delete(LancamentoDomain domain);
}
