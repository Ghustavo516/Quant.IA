package com.quantia.application.usecase.usuario.implementation;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.usuario.ConsultaUsuarioUseCase;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.UsuarioDomain;

import org.springframework.stereotype.Service;

@Service
public class ConsultaUsuarioUseCaseImpl implements ConsultaUsuarioUseCase {

    private final UsuarioTelegramUseCase telegram;
    private final CarteiraUsuarioUseCase carteiras;
    private final AlertaUsuarioUseCase alertas;

    public ConsultaUsuarioUseCaseImpl(UsuarioTelegramUseCase telegram,
                                      CarteiraUsuarioUseCase carteiras,
                                      AlertaUsuarioUseCase alertas) {
        this.telegram = telegram;
        this.carteiras = carteiras;
        this.alertas = alertas;
    }

    @Override
    public UsuarioDomain consultar(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new BadRequestException("Usuário não identificado");
        }

        UsuarioDomain usuario = new UsuarioDomain();
        usuario.setIdUsuario(usuarioId);
        usuario.setIdTelegramUsuario(telegram.buscarTelegram(usuarioId).orElse(null));
        usuario.setCarteiras(carteiras.listar(usuarioId));
        usuario.setAlertaDomains(alertas.listar(usuarioId));
        return usuario;
    }
}
