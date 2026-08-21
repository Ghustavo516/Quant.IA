package com.tracker.deepvalue.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "carteira")
@EntityListeners(AuditingEntityListener.class)
public class CarteiraEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idUsuario;

    private String nome;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime dataCriacao;

    @OneToMany(mappedBy = "carteira", fetch = FetchType.LAZY)
    private List<LancamentoEntity> lancamentos;

    @OneToMany(mappedBy = "carteira", fetch = FetchType.LAZY)
    private List<AlertaEntity> alertas;

    @OneToMany(mappedBy = "carteira", fetch = FetchType.LAZY)
    private List<MetaEntity> metas;
}
