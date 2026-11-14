package com.quantia.infrastructure.database.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "usuario_telegram")
public class UsuarioTelegramEntity {

    @Id
    private Long idUsuario;

    @Column(unique = true)
    private Long idTelegramUsuario;

    private Long idConversaTelegram;

    @Column(unique = true, length = 64)
    private String codigoHash;

    private Instant codigoExpiraEm;
}
