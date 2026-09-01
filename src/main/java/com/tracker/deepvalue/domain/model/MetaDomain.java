package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Deprecated
public class MetaDomain {

    /**
     * Classe vai ser desabilitada nessa versão do projeto pois atualamente não faz sentido isso
     * */
    private Long id;
    private Long idUsuario;
    private String descricao;
    private BigDecimal valorAlvo;
    private LocalDate prazo;
    private CarteiraDomain carteiraDomain;
    private AtivoDomain ativoDomain;
}
