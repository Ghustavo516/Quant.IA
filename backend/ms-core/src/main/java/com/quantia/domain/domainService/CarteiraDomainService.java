package com.quantia.domain.domainService;

import com.quantia.domain.model.CarteiraDomain;

import java.util.List;

public interface CarteiraDomainService {

    CarteiraDomain getId(Long id);

    List<CarteiraDomain> getAll();

    List<CarteiraDomain> getAllByUsuarioId(Long userId);

    List<CarteiraDomain> getAllByTelegramUserId(Long telegramUserId);

    List<CarteiraDomain> getByNome(String nome, Long userId);

    List<CarteiraDomain> getByNomeAndTelegramUserId(String nome, Long telegramUserId);

    CarteiraDomain save(CarteiraDomain domain);

    void delete(CarteiraDomain domain);
}
