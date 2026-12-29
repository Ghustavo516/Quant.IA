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
    public AlertaDomain criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo) {
        return criar(usuarioId, ticket, condicao, precoAlvo, null, null);
    }

    @Override
    public AlertaDomain criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo,
            BigDecimal precoMaximo, String moeda) {
        validarUsuario(usuarioId);
        if (ticket == null || !ticket.trim().matches("[a-zA-Z0-9.\\-]{1,32}") || condicao == null
                || !ValidadorPreco.valido(precoAlvo, 4, 15)) {
            throw new BadRequestException("Informe ticker, condição e preço alvo válidos");
        }
        String codigo = ticket.trim().toUpperCase(Locale.ROOT);
        String divisa = moeda == null || moeda.isBlank() ? null : moeda.trim().toUpperCase(Locale.ROOT);
        if (divisa == null) {
            if (!codigo.matches("[A-Z]{4}[0-9]{1,2}F?(\\.SA)?")) {
                throw new BadRequestException("Informe a moeda do alerta, por exemplo USD para ações dos EUA.");
            }
            divisa = "BRL";
        }
        try {
            java.util.Currency.getInstance(divisa);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Informe uma moeda válida, como BRL ou USD.");
        }
        if (condicao == TipoCondicaoAlertaEnum.ENTRE) {
            if (!ValidadorPreco.valido(precoMaximo, 4, 15) || precoMaximo.compareTo(precoAlvo) < 0) {
                throw new BadRequestException("Informe a faixa com preço mínimo e máximo válidos, em ordem crescente.");
            }
        } else if (precoMaximo != null) {
            throw new BadRequestException("Preço máximo só se aplica à condição ENTRE.");
        }
        if (condicao != TipoCondicaoAlertaEnum.ENTRE && "BRL".equals(divisa)) {
            return gateway.criar(usuarioId, codigo, condicao, precoAlvo);
        }
        return gateway.criar(usuarioId, codigo, condicao, precoAlvo, precoMaximo, divisa);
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
