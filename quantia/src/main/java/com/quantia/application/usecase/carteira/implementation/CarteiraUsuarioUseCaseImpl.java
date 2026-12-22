package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.gateway.CarteiraUsuarioGateway;
import com.quantia.application.usecase.ValidadorPreco;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoLancamentoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.CarteiraPosicoesDomain;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class CarteiraUsuarioUseCaseImpl implements CarteiraUsuarioUseCase {

    private final CarteiraUsuarioGateway gateway;

    public CarteiraUsuarioUseCaseImpl(CarteiraUsuarioGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public List<CarteiraDomain> listar(Long usuarioId) {
        validarUsuario(usuarioId);
        return gateway.listar(usuarioId);
    }

    @Override
    public List<CarteiraDomain> listarResumo(Long usuarioId) {
        validarUsuario(usuarioId);
        return gateway.listarResumo(usuarioId);
    }

    @Override
    public CarteiraDomain buscar(Long usuarioId, Long carteiraId) {
        validarUsuario(usuarioId);
        validarCarteira(carteiraId);
        return gateway.buscar(usuarioId, carteiraId)
                .orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));
    }

    @Override
    public CarteiraPosicoesDomain consultarPosicoes(Long usuarioId, Long carteiraId) {
        validarUsuario(usuarioId);
        validarCarteira(carteiraId);
        return gateway.consultarPosicoes(usuarioId, carteiraId)
                .orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));
    }

    @Override
    public List<AtivoLancamentoVariavelDomain> listarLancamentos(
            Long usuarioId, Long carteiraId, String ticket, int pagina, int tamanho) {
        validarUsuario(usuarioId);
        validarCarteira(carteiraId);
        if (ticket == null
                || !ticket.trim().matches("[a-zA-Z0-9.\\-]{1,32}")
                || pagina < 0
                || tamanho < 1
                || tamanho > 100) {
            throw new BadRequestException(
                    "Informe ativo e paginação válidos (até 100 lançamentos por página)");
        }
        return gateway.listarLancamentos(
                usuarioId, carteiraId, ticket.trim().toUpperCase(Locale.ROOT), pagina, tamanho);
    }

    @Override
    public CarteiraDomain criar(Long usuarioId, String nome) {
        validarUsuario(usuarioId);
        return gateway.criar(usuarioId, validarNome(nome));
    }

    @Override
    public CarteiraDomain renomear(Long usuarioId, Long carteiraId, String nome) {
        validarUsuario(usuarioId);
        validarCarteira(carteiraId);
        return gateway.renomear(usuarioId, carteiraId, validarNome(nome));
    }

    @Override
    public void excluir(Long usuarioId, Long carteiraId) {
        validarUsuario(usuarioId);
        validarCarteira(carteiraId);
        gateway.excluir(usuarioId, carteiraId);
    }

    @Override
    public void registrarLancamento(
            Long usuarioId,
            Long carteiraId,
            String ticket,
            TipoOperacaoEnum tipo,
            Integer quantidade,
            BigDecimal precoUnitario,
            LocalDateTime data) {
        validarUsuario(usuarioId);
        if (carteiraId == null
                || carteiraId <= 0
                || ticket == null
                || ticket.isBlank()
                || tipo == null
                || quantidade == null
                || quantidade <= 0
                || !ValidadorPreco.valido(precoUnitario, 2, 36)) {
            throw new BadRequestException(
                    "Informe carteira, ticket, tipo e quantidade válidos e preço com até duas casas"
                            + " decimais");
        }
        gateway.registrarLancamento(
                usuarioId,
                carteiraId,
                ticket.trim().toUpperCase(Locale.ROOT),
                tipo,
                quantidade,
                precoUnitario,
                data == null ? LocalDateTime.now() : data);
    }

    private void validarCarteira(Long carteiraId) {
        if (carteiraId == null || carteiraId <= 0) {
            throw new BadRequestException("Informe uma carteira válida");
        }
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank() || nome.trim().length() > 255) {
            throw new BadRequestException("Informe um nome de carteira válido");
        }
        return nome.trim();
    }

    private void validarUsuario(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new BadRequestException("Usuário não identificado");
        }
    }
}
