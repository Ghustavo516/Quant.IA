package com.quantia.domain.enums;

import java.math.BigDecimal;

public enum TipoCondicaoAlertaEnum {
    MAIOR,
    MAIOR_IGUAL,
    MENOR,
    MENOR_IGUAL,
    IGUAL;

    public boolean atingida(BigDecimal preco, BigDecimal alvo) {
        int comparacao = preco.compareTo(alvo);
        return switch (this) {
            case MAIOR -> comparacao > 0;
            case MAIOR_IGUAL -> comparacao >= 0;
            case MENOR -> comparacao < 0;
            case MENOR_IGUAL -> comparacao <= 0;
            case IGUAL -> comparacao == 0;
        };
    }
}
