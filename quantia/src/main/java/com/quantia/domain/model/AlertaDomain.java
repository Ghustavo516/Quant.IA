package com.quantia.domain.model;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class AlertaDomain {

    private Long id;
    private Long idUsuario;
    private AtivoVariavelDomain ativo;
    private TipoCondicaoAlertaEnum condicao;
    private BigDecimal precoAlvo;

    private BigDecimal precoMaximo;

    private String moeda = "BRL";
    private StatusAlertaEnum status;
    private Date dataCriacao;
}
