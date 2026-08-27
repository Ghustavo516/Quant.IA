package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

import java.util.List;
import java.util.Optional;

public interface LancamentoGateway {

    Optional<LancamentoDomain> getId(Long id);

    List<LancamentoDomain> getAll();

    void delete(LancamentoDomain domain);
}
