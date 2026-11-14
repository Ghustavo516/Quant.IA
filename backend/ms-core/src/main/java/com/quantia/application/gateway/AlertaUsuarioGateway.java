package com.quantia.application.gateway;

import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.Alerta;

import java.math.BigDecimal;
import java.util.List;

public interface AlertaUsuarioGateway {

    List<Alerta> listar(Long usuarioId);
    Alerta criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo);
    void cancelar(Long usuarioId, Long alertaId);
}
