package com.quantia.application.dto;

import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.StatusAlertaEnum;

import java.time.LocalDate;

public record AlertaFilter(String precoAlvo,
                           TipoCondicaoAlertaEnum condicao,
                           StatusAlertaEnum status,
                           LocalDate dataCriacao) {
}
