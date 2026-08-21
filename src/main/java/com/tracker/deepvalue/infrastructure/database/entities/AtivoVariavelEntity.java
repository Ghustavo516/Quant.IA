package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.TipoVariavelEnum;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "ativo_var")
@PrimaryKeyJoinColumn(name = "id")
public class AtivoVariavelEntity extends AtivoEntity {

    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoVariavelEnum tipoVariavelEnum;

    private String setor;

    @OneToMany(mappedBy = "ativoVariavel", fetch = FetchType.LAZY)
    private List<CotacaoEntity> cotacoes;

    @OneToMany(mappedBy = "ativoVariavel", fetch = FetchType.LAZY)
    private List<EventoCorporativoEntity> eventosCorporativos;

    @OneToMany(mappedBy = "ativo", fetch = FetchType.LAZY)
    private List<LancamentoVariavelEntity> lancamentos;
}
