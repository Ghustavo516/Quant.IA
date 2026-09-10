package com.quantia.application.gateway;

import com.quantia.domain.model.LancamentoDomain;

import java.util.List;
import java.util.Optional;

public interface LancamentoGateway {

    Optional<LancamentoDomain> getId(Long id);

    List<LancamentoDomain> getAll();

    void delete(LancamentoDomain domain);
}
