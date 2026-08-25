package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;

public interface CarteiraDomainService {

    CarteiraDomain getId(Long id);

    List<CarteiraDomain> getAll();

    CarteiraDomain save(CarteiraDomain domain);

    void delete(CarteiraDomain domain);
}
