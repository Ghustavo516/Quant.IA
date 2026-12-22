package com.quantia.infrastructure.database.entities;

import com.quantia.infrastructure.database.enums.EstadoTarefaTelegramEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(
        name = "tarefa_telegram",
        indexes = @Index(name = "idx_tarefa_pendente", columnList = "estado,rapida,id"))
public class TarefaTelegramEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String chave;

    @Column(nullable = false)
    private Long chatId;

    @Column(nullable = false)
    private Long usuarioTelegram;

    @Column(nullable = false, length = 16000)
    private String mensagem;

    @Column(nullable = false)
    private boolean rapida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTarefaTelegramEnum estado;

    @Lob private String resposta;

    @Column(nullable = false)
    private boolean entregue;

    @Column(nullable = false)
    private int tentativasEnvio;

    @Column(nullable = false)
    private LocalDateTime proximaTentativa;

    @Column(nullable = false)
    private LocalDateTime criadaEm;
}
