package com.quantia.application.gateway;

import com.quantia.domain.model.CarteiraDomain;

import java.util.List;
import java.util.Optional;

public interface CarteiraGateway {

    Optional<CarteiraDomain> getId(Long id);

    List<CarteiraDomain> getAll();

    CarteiraDomain save(CarteiraDomain carteiraDomain);

    void delete(CarteiraDomain carteiraDomain);
}
