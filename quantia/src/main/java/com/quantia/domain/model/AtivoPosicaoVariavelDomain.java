package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AtivoPosicaoVariavelDomain {

    private Long id;

    private AtivoVariavelDomain ativoVariavel;

    private List<AtivoLancamentoVariavelDomain> ativoLancamentoList;
}
