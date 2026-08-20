package com.tracker.deepvalue.application.dto;

import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;

import java.time.LocalDate;

public record AlertaFilter(String precoAlvo,
                           TipoCondicaoAlertaEnum condicao,
                           StatusAlertaEnum status,
                           LocalDate dataCriacao) {
}
