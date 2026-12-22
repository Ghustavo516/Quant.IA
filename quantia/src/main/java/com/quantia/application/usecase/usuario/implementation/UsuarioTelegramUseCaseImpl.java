package com.quantia.application.usecase.usuario.implementation;

import com.quantia.application.gateway.UsuarioGateway;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.UsuarioDomain;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UsuarioTelegramUseCaseImpl implements UsuarioTelegramUseCase {

    private final UsuarioGateway gateway;

    public UsuarioTelegramUseCaseImpl(UsuarioGateway gateway) {
        this.gateway = gateway;
    }

    @Transactional
    @Override
    public UsuarioDomain obterOuCriar(Long telegramId, Long chatId) {
        if (telegramId == null || telegramId <= 0 || chatId == null || chatId <= 0) {
            throw new BadRequestException("Usuário do Telegram não identificado");
        }
        UsuarioDomain usuario =
                gateway.buscarPorTelegram(telegramId)
                        .orElseGet(
                                () -> {
                                    UsuarioDomain novo = new UsuarioDomain();
                                    novo.setIdTelegramUsuario(telegramId);
                                    return novo;
                                });
        if (usuario.getIdUsuario() == null || !chatId.equals(usuario.getIdConversaTelegram())) {
            usuario.setIdConversaTelegram(chatId);
            usuario = gateway.salvar(usuario);
        }
        return usuario;
    }

    @Transactional(readOnly = true)
    @Override
    public Long buscarIdPorTelegram(Long telegramId) {
        if (telegramId == null || telegramId <= 0) {
            throw new BadRequestException("Usuário do Telegram não identificado");
        }
        return gateway.buscarPorTelegram(telegramId)
                .map(UsuarioDomain::getIdUsuario)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Usuário do Telegram não encontrado"));
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Long> buscarTelegram(Long usuarioId) {
        return gateway.buscarPorId(usuarioId).map(UsuarioDomain::getIdTelegramUsuario);
    }
}
