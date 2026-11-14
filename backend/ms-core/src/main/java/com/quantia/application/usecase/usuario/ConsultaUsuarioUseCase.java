package com.quantia.application.usecase.usuario;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.UsuarioDomain;
import org.springframework.stereotype.Service;

@Service
public class ConsultaUsuarioUseCase {

    private final TelegramVinculoUseCase telegram;
    private final CarteiraUsuarioUseCase carteiras;
    private final AlertaUsuarioUseCase alertas;

    public ConsultaUsuarioUseCase(TelegramVinculoUseCase telegram, CarteiraUsuarioUseCase carteiras,
                                  AlertaUsuarioUseCase alertas) {
        this.telegram = telegram;
        this.carteiras = carteiras;
        this.alertas = alertas;
    }

    public UsuarioDomain consultar(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new BadRequestException("Usuário não identificado");
        }
        UsuarioDomain usuario = new UsuarioDomain();
        usuario.setIdUsuario(usuarioId);
        usuario.setIdTelegramUsuario(telegram.buscarTelegram(usuarioId).orElse(null));
        usuario.setCarteiras(carteiras.listar(usuarioId));
        usuario.setAlertas(alertas.listar(usuarioId));
        return usuario;
    }
}
