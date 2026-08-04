package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;
import java.util.Optional;

public interface CarteiraGateway {

    Optional<CarteiraDomain> buscaCarterira(Long id);

    List<CarteiraDomain> buscaTodasCarteiras();

    CarteiraDomain cadastraCarteira(CarteiraDomain carteiraDomain);

    void encerra(CarteiraDomain carteiraDomain);
}
