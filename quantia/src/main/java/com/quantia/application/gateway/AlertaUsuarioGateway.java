package com.quantia.application.gateway;

import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AlertaUsuarioGateway {

    List<AlertaDomain> listar(Long usuarioId);

    AlertaDomain criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo);

    Optional<AlertaDomain> buscarParaAlteracao(Long id);

    void marcarDisparado(Long id);

    AlertaDomain criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo,
            BigDecimal precoMaximo, String moeda);

    void cancelar(Long usuarioId, Long alertaId);
}
