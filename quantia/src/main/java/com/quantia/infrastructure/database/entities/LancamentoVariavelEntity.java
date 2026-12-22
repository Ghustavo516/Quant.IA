package com.quantia.infrastructure.database.entities;

import com.quantia.domain.enums.FonteEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(
        name = "lancamento_var",
        indexes = @Index(name = "ix_lancamento_carteira_data", columnList = "carteira_id,data,id"))
public class LancamentoVariavelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carteira_id")
    private CarteiraEntity carteira;

    private java.time.LocalDateTime data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOperacaoEnum tipoOperacaoEnum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FonteEnum fonteEnum;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posicao_id")
    private AtivoPosicaoEntity posicao;

    private BigDecimal quantidade;

    private BigDecimal precoUnitario;
}
