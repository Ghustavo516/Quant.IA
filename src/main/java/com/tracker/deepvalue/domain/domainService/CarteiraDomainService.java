package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;

public interface CarteiraDomainService {

    CarteiraDomain consultaPorId(Long idCarteira);

    List<CarteiraDomain> consultaAllCarteira();

    CarteiraDomain cadastraCarteria(CarteiraDomain domain);

    void encerraCarteira(CarteiraDomain carteiraDomain);
}
