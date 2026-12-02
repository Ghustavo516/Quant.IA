package com.quantia.application.usecase;

import java.math.BigDecimal;

public final class PrecoValidator {

    private PrecoValidator() {
    }

    public static boolean valido(BigDecimal preco, int casasDecimais, int digitosInteiros) {
        if (preco == null || preco.signum() <= 0) {
            return false;
        }
        BigDecimal valor = preco.stripTrailingZeros();
        int decimais = Math.max(0, valor.scale());
        int inteiros = Math.max(0, valor.precision() - valor.scale());
        return decimais <= casasDecimais && inteiros <= digitosInteiros;
    }
}
