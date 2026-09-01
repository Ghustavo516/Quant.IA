package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.CanalNotificacaoEnum;
import com.tracker.deepvalue.domain.enums.StatusNotificacaoEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Deprecated

/**
 * Classe desabilitada pois, isso deveria ficar dentro de microservico de
 * usuario para armazenar a configuracao de notificacao do servico e nao no cadatro de ativos
 * */
public class NotificacaoDomain {

    private Long id;
    private AlertaDomain alertaDomain;
    private CanalNotificacaoEnum canalEnum;
    private LocalDateTime dataEnvio;
    private StatusNotificacaoEnum statusNotificacaoEnum;
}
