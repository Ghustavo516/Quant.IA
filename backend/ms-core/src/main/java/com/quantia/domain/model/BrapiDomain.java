package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class BrapiDomain {

    private List<BrapiAtivoDomain> results;
    private Instant requestedAt;
    private Long took;

    public String getAtivo(){
        return getPrimeiroAtivo()
                .map(BrapiAtivoDomain::symbol)
                .orElse(null);
    }

    public BigDecimal getValorAtual() {
        return getPrimeiroAtivo()
                .map(BrapiAtivoDomain::regularMarketPrice)
                .orElse(null);
    }

    public Date getData() {
        return getPrimeiroAtivo()
                .map(BrapiAtivoDomain::regularMarketTime)
                .map(Date::from)
                .orElse(null);
    }

    private Optional<BrapiAtivoDomain> getPrimeiroAtivo() {
        return Optional.ofNullable(results)
                .filter(lista -> !lista.isEmpty())
                .map(lista -> lista.get(0));
    }
}
