package com.quantia.application.usecase;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class PrecoValidatorTest {

    @Test
    void rejeitaExpoentesQueTransbordamCalculoDeDigitosInteiros() {
        assertFalse(PrecoValidator.valido(new BigDecimal("1E+2147483647"), 4, 15));
        assertFalse(PrecoValidator.valido(new BigDecimal(BigInteger.ONE, Integer.MIN_VALUE), 4, 15));
    }

    @Test
    void rejeitaEscalaQueTransbordaAoRemoverZeros() {
        assertFalse(PrecoValidator.valido(new BigDecimal(BigInteger.TEN, Integer.MIN_VALUE), 4, 15));
    }

    @Test
    void respeitaLimitesDaColunaSemRejeitarZerosDecimaisExtras() {
        assertTrue(PrecoValidator.valido(new BigDecimal("999999999999999.999900"), 4, 15));
        assertTrue(PrecoValidator.valido(new BigDecimal("0.0001"), 4, 15));
        assertFalse(PrecoValidator.valido(new BigDecimal("1000000000000000"), 4, 15));
        assertFalse(PrecoValidator.valido(new BigDecimal("0.00001"), 4, 15));
        assertFalse(PrecoValidator.valido(BigDecimal.ZERO, 4, 15));
        assertFalse(PrecoValidator.valido(BigDecimal.ONE.negate(), 4, 15));
        assertFalse(PrecoValidator.valido(null, 4, 15));
    }
}
