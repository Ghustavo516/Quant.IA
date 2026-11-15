package com.quantia.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "ativo_posicao")
public class AtivoPosicaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carteira_id", nullable = false)
    private CarteiraEntity carteira;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ativo_mercado_id", nullable = false)
    private AtivoMercadoEntity ativoMercado;

    @OneToMany(mappedBy = "posicao", fetch = FetchType.LAZY)
    private List<LancamentoVariavelEntity> lancamentos;
}
