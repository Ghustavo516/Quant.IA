package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AtivoPosicaoVariavel {

    private Long id;
    private AtivoVariavel ativoVariavel;
    private List<AtivoLancamentoVariavel> ativoLancamentoList;
}
