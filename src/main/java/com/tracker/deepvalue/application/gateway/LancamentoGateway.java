package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.LancamentoDomain;

import java.util.Optional;

public interface LancamentoGateway {

    Optional<LancamentoDomain> getId(Long id);

    void delete(LancamentoDomain domain);
}
