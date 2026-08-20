package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.CanalNotificacaoEnum;
import com.tracker.deepvalue.domain.enums.StatusNotificacaoEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class NotificacaoDomain {

    private Long id;
    private AlertaDomain alertaDomain;
    private CanalNotificacaoEnum canalEnum;
    private LocalDateTime dataEnvio;
    private StatusNotificacaoEnum statusNotificacaoEnum;
}
