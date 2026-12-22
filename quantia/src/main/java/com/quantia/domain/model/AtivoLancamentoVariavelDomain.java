package com.quantia.domain.model;

import com.quantia.domain.enums.TipoOperacaoEnum;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class AtivoLancamentoVariavelDomain {

    private Long id;
    private AtivoPosicaoVariavelDomain ativoPosicao;
    private TipoOperacaoEnum tipoOperacao;
    private BigDecimal precoUnitario;
    private Integer quantidade;
    private Date data;
}
