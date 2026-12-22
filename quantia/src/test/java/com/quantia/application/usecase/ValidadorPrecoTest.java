package com.quantia.application.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

class ValidadorPrecoTest {

    @Test
    void rejeitaExpoentesQueTransbordamCalculoDeDigitosInteiros() {
        assertFalse(ValidadorPreco.valido(new BigDecimal("1E+2147483647"), 4, 15));
        assertFalse(
                ValidadorPreco.valido(new BigDecimal(BigInteger.ONE, Integer.MIN_VALUE), 4, 15));
    }

    @Test
    void rejeitaEscalaQueTransbordaAoRemoverZeros() {
        assertFalse(
                ValidadorPreco.valido(new BigDecimal(BigInteger.TEN, Integer.MIN_VALUE), 4, 15));
    }

    @Test
    void respeitaLimitesDaColunaSemRejeitarZerosDecimaisExtras() {
        assertTrue(ValidadorPreco.valido(new BigDecimal("999999999999999.999900"), 4, 15));
        assertTrue(ValidadorPreco.valido(new BigDecimal("0.0001"), 4, 15));
        assertFalse(ValidadorPreco.valido(new BigDecimal("1000000000000000"), 4, 15));
        assertFalse(ValidadorPreco.valido(new BigDecimal("0.00001"), 4, 15));
        assertFalse(ValidadorPreco.valido(BigDecimal.ZERO, 4, 15));
        assertFalse(ValidadorPreco.valido(BigDecimal.ONE.negate(), 4, 15));
        assertFalse(ValidadorPreco.valido(null, 4, 15));
    }
}
