package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.StatusNotificacaoEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class NotificacaoDomain {

    private Long id;
    private AlertaDomain alertaDomain;
    private LocalDate dataEnvio;
    private StatusNotificacaoEnum statusNotificacaoEnum;
}
