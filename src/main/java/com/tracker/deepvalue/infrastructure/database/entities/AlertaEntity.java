package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "alerta")
@EntityListeners(AuditingEntityListener.class)
public class AlertaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carteira_id")
    private CarteiraEntity carteira;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ativo_id")
    private AtivoEntity ativo;

    private BigDecimal precoAlvo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipocondicao", nullable = false)
    private TipoCondicaoAlertaEnum tipoCondicaoAlertaEnum;

    @Enumerated(EnumType.STRING)
    @Column(name = "statusalerta", nullable = false)
    private StatusAlertaEnum statusAlertaEnum;

    @CreatedDate
    @Column(updatable = false)
    private LocalDate dataCriacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regra_alerta_id")
    private RegraAlertaEntity regraAlerta;

    @OneToMany(mappedBy = "alerta", fetch = FetchType.LAZY)
    private List<NotificacaoEntity> notificacoes;
}
