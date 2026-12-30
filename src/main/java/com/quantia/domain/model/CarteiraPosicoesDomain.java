package com.quantia.domain.model;

import java.util.List;

public record CarteiraPosicoesDomain(Long id, String nome, List<PosicaoSaldoDomain> posicoes) {

    public CarteiraPosicoesDomain {
        posicoes = List.copyOf(posicoes);
    }
}
