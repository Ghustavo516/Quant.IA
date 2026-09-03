package com.quantia.domain.domainService;

import com.quantia.domain.model.AtivoDomain;

import java.util.List;

public interface AtivoDomainService {

    AtivoDomain getId(Long id);

    List<AtivoDomain> getAll();

    void delete(AtivoDomain domain);
}
