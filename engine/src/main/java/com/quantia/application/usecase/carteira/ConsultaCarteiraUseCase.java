package com.quantia.application.usecase.carteira;

import com.quantia.domain.model.CarteiraDomain;

import java.util.Optional;

public interface ConsultaCarteiraUseCase {

    CarteiraDomain consultaCarteira(Long id);
}
