package com.tracker.deepvalue.application.usecase.carteira;

import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.Optional;

public interface ConsultaCarteiraUseCase {

    Optional<CarteiraDomain> consultaCarteiraPorId(Long id);
}
