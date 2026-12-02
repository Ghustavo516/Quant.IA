package com.quantia.application.usecase.alerta;

import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

import java.math.BigDecimal;
import java.util.List;

public interface AlertaUsuarioUseCase {

    List<AlertaDomain> listar(Long usuarioId);

    AlertaDomain criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo);

    void cancelar(Long usuarioId, Long alertaId);
}
