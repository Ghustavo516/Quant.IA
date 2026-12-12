package com.quantia.application.usecase;

import java.math.BigDecimal;

public final class ValidadorPreco {

    private ValidadorPreco() {
    }

    public static boolean valido(BigDecimal preco, int casasDecimais, int digitosInteiros) {
        if (preco == null || preco.signum() <= 0) {
            return false;
        }
        try {
            BigDecimal valor = preco.stripTrailingZeros();
            int decimais = Math.max(0, valor.scale());
            long inteiros = Math.max(0L, (long) valor.precision() - valor.scale());
            return decimais <= casasDecimais && inteiros <= digitosInteiros;
        } catch (ArithmeticException exception) {
            // A remoção de zeros pode exceder o limite de escala do BigDecimal.
            return false;
        }
    }
}
