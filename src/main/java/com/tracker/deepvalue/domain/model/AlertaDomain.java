package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AlertaDomain {

    private Long id;
    private Long idUsuario;
    private CarteiraDomain carteiraDomain;
    private AtivoDomain ativoDomain;
    private BigDecimal precoAlvo;
    private TipoCondicaoAlertaEnum condicaoEnum;
    private StatusAlertaEnum statusAlertaEnum;
    private LocalDate dataCriacao;
    private RegraAlertaDomain regraAlertaDomain;
    private List<NotificacaoDomain> notificacoes;
}
