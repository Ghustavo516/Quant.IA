package com.quantia.application.usecase.alerta;

import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.application.usecase.PrecoValidator;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.Alerta;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class AlertaUsuarioUseCase {

    private final AlertaUsuarioGateway gateway;

    public AlertaUsuarioUseCase(AlertaUsuarioGateway gateway) {
        this.gateway = gateway;
    }

    public List<Alerta> listar(Long usuarioId) {
        validarUsuario(usuarioId);
        return gateway.listar(usuarioId);
    }

    public Alerta criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo) {
        validarUsuario(usuarioId);
        if (ticket == null || ticket.isBlank() || condicao == null || !PrecoValidator.valido(precoAlvo, 4, 15)) {
            throw new BadRequestException("Informe ticket, condição e preço alvo válidos");
        }
        return gateway.criar(usuarioId, ticket.trim().toUpperCase(Locale.ROOT), condicao, precoAlvo);
    }

    public void cancelar(Long usuarioId, Long alertaId) {
        validarUsuario(usuarioId);
        if (alertaId == null || alertaId <= 0) {
            throw new BadRequestException("Informe um alerta válido");
        }
        gateway.cancelar(usuarioId, alertaId);
    }

    private void validarUsuario(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new BadRequestException("Usuário não identificado");
        }
    }
}
