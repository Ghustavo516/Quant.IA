package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CarteiraDomain {

    private Long id;
    private Long idUsuario;
    private Long idTelegramUser;
    private String nome;
    private LocalDateTime dataCriacao;
    private List<AtivoDomain> ativos;
}
