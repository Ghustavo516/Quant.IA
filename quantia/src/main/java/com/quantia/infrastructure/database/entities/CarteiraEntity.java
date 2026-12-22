package com.quantia.infrastructure.database.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "carteira", indexes = @Index(name = "ix_carteira_usuario", columnList = "id_usuario"))
public class CarteiraEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_usuario")
    private Long idUsuario;

    private String nome;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime dataCriacao;

    @OneToMany(mappedBy = "carteira", fetch = FetchType.LAZY)
    private List<AtivoPosicaoEntity> posicoes;
}
