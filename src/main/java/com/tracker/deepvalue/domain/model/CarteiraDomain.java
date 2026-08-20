package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class CarteiraDomain {

    private Long id;
    private Long idUsuario;
    private String nome;
    private LocalDate dataCriacao;
    private List<LancamentoDomain> lancamentoDomainList;
}
