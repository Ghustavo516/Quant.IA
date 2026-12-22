package com.quantia.infrastructure.database.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(
        name = "operacao_executada",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_operacao_requisicao",
                        columnNames = {"atualizacao", "chave"}))
public class OperacaoExecutadaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String atualizacao;

    @Column(nullable = false, length = 64)
    private String chave;

    @Lob
    @Column(nullable = false)
    private String resposta;

    @Column(nullable = false)
    private LocalDateTime criadaEm;
}
