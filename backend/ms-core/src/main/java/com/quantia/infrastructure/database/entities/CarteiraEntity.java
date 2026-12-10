package com.quantia.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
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
    private List<AtivoPosicaoEntity> posicoes;
}
