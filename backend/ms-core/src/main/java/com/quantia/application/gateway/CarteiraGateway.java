package com.quantia.application.gateway;

import com.quantia.domain.model.CarteiraDomain;

import java.util.List;
import java.util.Optional;

public interface CarteiraGateway {

    Optional<CarteiraDomain> getCarteiraById(Long idCarteira);

    List<CarteiraDomain> getAllCarteiras();

    List<CarteiraDomain> getAllCarteirasByUsuarioId(Long idUsuario);

    List<CarteiraDomain> getAllCarteirasByTelegramUserId(Long telegramUserId);

    CarteiraDomain saveOrUpdateCarteira(CarteiraDomain carteiraDomain);

    List<CarteiraDomain> getByNome(String nome, Long userId);

    List<CarteiraDomain> getByNomeAndTelegramUserId(String nome, Long telegramUserId);

    void deleteCarteira(CarteiraDomain carteiraDomain);
}
