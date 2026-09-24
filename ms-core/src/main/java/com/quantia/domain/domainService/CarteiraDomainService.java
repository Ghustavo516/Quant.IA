package com.quantia.domain.domainService;

import com.quantia.domain.model.CarteiraDomain;

import java.util.List;

public interface CarteiraDomainService {

    CarteiraDomain getId(Long id);

    List<CarteiraDomain> getAll();

    List<CarteiraDomain> getAllByUsuarioId(Long idUsuario);

    CarteiraDomain save(CarteiraDomain domain);

    void delete(CarteiraDomain domain);
}
