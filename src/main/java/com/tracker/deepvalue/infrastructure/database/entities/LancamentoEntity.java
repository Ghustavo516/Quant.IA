package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.FonteEnum;
import com.tracker.deepvalue.domain.enums.TipoOperacaoEnum;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "lancamento")
@Inheritance(strategy = InheritanceType.JOINED)
public class LancamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carteira_id")
    private CarteiraEntity carteira;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ativo_id")
    private AtivoEntity ativo;

    private LocalDateTime data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOperacaoEnum tipoOperacaoEnum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FonteEnum fonteEnum;
}
