package com.quantia.application.usecase.carteira;

import com.quantia.domain.model.CarteiraDomain;

import java.util.List;

public interface ConsultaAllCarteirasUseCase {

    List<CarteiraDomain> consultaAllCarteriras();

    List<CarteiraDomain> consultaAllCarteiraByUser(Long userId);

    List<CarteiraDomain> consultaAllCarteirasByTelegramUser(Long telegramUserId);
}
