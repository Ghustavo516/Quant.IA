package com.quantia.infrastructure.database.entities;

import com.quantia.domain.enums.FonteEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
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

    private LocalDateTime data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOperacaoEnum tipoOperacaoEnum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FonteEnum fonteEnum;
}
