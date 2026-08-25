package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public interface AtivoDomainService {

    AtivoDomain getId(Long id);

    List<AtivoDomain> getAll();

    void delete(AtivoDomain domain);
}
