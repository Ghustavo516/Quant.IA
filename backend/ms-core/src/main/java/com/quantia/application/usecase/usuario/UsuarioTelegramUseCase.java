package com.quantia.application.usecase.usuario;

import com.quantia.domain.model.UsuarioDomain;

import java.util.Optional;

public interface UsuarioTelegramUseCase {

    UsuarioDomain obterOuCriar(Long telegramId, Long chatId);

    Long buscarIdPorTelegram(Long telegramId);

    Optional<Long> buscarTelegram(Long usuarioId);
}

