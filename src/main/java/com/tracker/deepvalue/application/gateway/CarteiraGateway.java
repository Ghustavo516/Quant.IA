package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;
import java.util.Optional;

public interface CarteiraGateway {

    Optional<CarteiraDomain> getId(Long id);

    List<CarteiraDomain> getAll();

    CarteiraDomain save(CarteiraDomain carteiraDomain);

    void delete(CarteiraDomain carteiraDomain);
}
