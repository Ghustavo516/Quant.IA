package com.tracker.deepvalue.application.dto;

import com.tracker.deepvalue.domain.enums.CondicaoEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;

import java.time.LocalDate;

public record AlertaFilter(String precoAlvo,
                           CondicaoEnum condicao,
                           StatusAlertaEnum status,
                           LocalDate dataCriacao) {
}
