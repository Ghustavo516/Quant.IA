package com.quantia.application.usecase.alerta;

import com.quantia.domain.model.CotacaoDomain;

public interface AlertaNotificacaoUseCase {

    void verificar(Long alertaId);

    void verificar(Long alertaId, CotacaoDomain cotacao);
}
