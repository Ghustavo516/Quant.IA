package com.quantia.infrastructure.database.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "ativo_posicao",
       uniqueConstraints = @UniqueConstraint(name = "uk_posicao_carteira_ativo",
                                             columnNames = {"carteira_id", "ativo_mercado_id"}))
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
