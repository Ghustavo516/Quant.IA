package com.quantia.infrastructure.database.entities;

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

    private Long idTelegramUser;

    private String nome;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime dataCriacao;

    @OneToMany(mappedBy = "carteira", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<AtivoEntity> ativos;
}
