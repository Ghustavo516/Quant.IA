package com.quantia.application.usecase.carteira;

import com.quantia.application.gateway.CarteiraUsuarioGateway;
import com.quantia.application.usecase.PrecoValidator;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CarteiraDomain;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class CarteiraUsuarioUseCase {

    private final CarteiraUsuarioGateway gateway;

    public CarteiraUsuarioUseCase(CarteiraUsuarioGateway gateway) {
        this.gateway = gateway;
    }

    public List<CarteiraDomain> listar(Long usuarioId) {
        validarUsuario(usuarioId);
        return gateway.listar(usuarioId);
    }

    public CarteiraDomain buscar(Long usuarioId, Long carteiraId) {
        validarUsuario(usuarioId);
        if (carteiraId == null || carteiraId <= 0) {
            throw new BadRequestException("Informe uma carteira válida");
        }
        return gateway.buscar(usuarioId, carteiraId)
                .orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));
    }

    public CarteiraDomain criar(Long usuarioId, String nome) {
        validarUsuario(usuarioId);
        return gateway.criar(usuarioId, validarNome(nome));
    }

    public CarteiraDomain renomear(Long usuarioId, Long carteiraId, String nome) {
        validarUsuario(usuarioId);
        validarCarteira(carteiraId);
        return gateway.renomear(usuarioId, carteiraId, validarNome(nome));
    }

    public void excluir(Long usuarioId, Long carteiraId) {
        validarUsuario(usuarioId);
        validarCarteira(carteiraId);
        gateway.excluir(usuarioId, carteiraId);
    }

    public void registrarLancamento(Long usuarioId, Long carteiraId, String ticket, TipoOperacaoEnum tipo,
                                    Integer quantidade, BigDecimal precoUnitario, LocalDateTime data) {
        validarUsuario(usuarioId);
        if (carteiraId == null || carteiraId <= 0 || ticket == null || ticket.isBlank()
                || tipo == null || quantidade == null || quantidade <= 0
                || !PrecoValidator.valido(precoUnitario, 2, 36)) {
            throw new BadRequestException(
                    "Informe carteira, ticket, tipo e quantidade válidos e preço com até duas casas decimais");
        }
        gateway.registrarLancamento(usuarioId, carteiraId, ticket.trim().toUpperCase(Locale.ROOT), tipo,
                quantidade, precoUnitario, data == null ? LocalDateTime.now() : data);
    }

    private void validarUsuario(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new BadRequestException("Usuário não identificado");
        }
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
}
