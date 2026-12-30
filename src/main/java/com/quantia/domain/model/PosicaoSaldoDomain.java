package com.quantia.domain.model;

import com.quantia.domain.enums.TipoVariavelEnum;

import java.math.BigDecimal;

public record PosicaoSaldoDomain(
        String ticket,
        String nome,
        TipoVariavelEnum tipo,
        BigDecimal quantidade) {
}
