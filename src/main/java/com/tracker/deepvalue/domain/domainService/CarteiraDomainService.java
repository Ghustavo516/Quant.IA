package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.CarteiraDomain;

public interface CarteiraDomainService {

    CarteiraDomain consultaPorId(Long idCarteira);

    CarteiraDomain cadastraOuAtualizaCarteira(CarteiraDomain domain);

    void deletaCarteira(Long idCarteira);
}
