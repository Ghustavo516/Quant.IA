package com.quantia.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Preço de uma sessão diária encerrada, sem ajuste por proventos. */
public record FechamentoDomain(String ativo, BigDecimal preco, LocalDate data, String moeda, String bolsa,
        String fonte, String unidade) {
    public FechamentoDomain(String ativo, BigDecimal preco, LocalDate data, String moeda, String bolsa, String fonte) {
        this(ativo, preco, data, moeda, bolsa, fonte, "MOEDA");
    }
}
