package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CarteiraDomain {

    private Long id;
    private Long idUsuario;
    private String nome;
    private LocalDateTime dataCriacao;
    private List<LancamentoDomain> lancamentos;
    private List<AlertaDomain> alertas;
    private List<MetaDomain> metas;
}
