package com.quantia.domain.model;

import com.quantia.domain.enums.CanalNotificacaoEnum;
import com.quantia.domain.enums.StatusNotificacaoEnum;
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
