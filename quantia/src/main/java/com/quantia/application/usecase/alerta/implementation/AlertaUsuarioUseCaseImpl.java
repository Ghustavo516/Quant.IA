package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.application.usecase.ValidadorPreco;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AlertaDomain;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class AlertaUsuarioUseCaseImpl implements AlertaUsuarioUseCase {

    private final AlertaUsuarioGateway gateway;

    public AlertaUsuarioUseCaseImpl(AlertaUsuarioGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public List<AlertaDomain> listar(Long usuarioId) {
        validarUsuario(usuarioId);
        return gateway.listar(usuarioId);
    }

    @Override
    public AlertaDomain criar(
            Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo) {
        validarUsuario(usuarioId);
        if (ticket == null
                || ticket.isBlank()
                || condicao == null
                || !ValidadorPreco.valido(precoAlvo, 4, 15)) {
            throw new BadRequestException("Informe ticket, condição e preço alvo válidos");
        }
        return gateway.criar(
                usuarioId, ticket.trim().toUpperCase(Locale.ROOT), condicao, precoAlvo);
    }

    @Override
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
