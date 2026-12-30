package com.quantia.application.usecase.ativo.implementation;

import com.quantia.application.gateway.AtivoMercadoGateway;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class AtivoMercadoUseCaseImpl implements AtivoMercadoUseCase {

    private final AtivoMercadoGateway gateway;

    public AtivoMercadoUseCaseImpl(AtivoMercadoGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public List<AtivoVariavelDomain> listar() {
        return gateway.listar();
    }

    @Override
    public AtivoVariavelDomain buscar(String ticket) {
        return gateway.buscarPorTicket(normalizarTicket(ticket))
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
    }

    @Override
    public AtivoVariavelDomain cadastrar(AtivoVariavelDomain ativo) {
        if (ativo == null
                || ativo.getNome() == null
                || ativo.getNome().isBlank()
                || ativo.getNome().trim().length() > 255
                || ativo.getTipo() == null) {
            throw new BadRequestException("Informe nome, ticket e tipo do ativo");
        }

        String ticket = normalizarTicket(ativo.getTicket());
        if (gateway.buscarPorTicket(ticket).isPresent()) {
            throw new BadRequestException("Já existe um ativo com este ticket");
        }

        AtivoVariavelDomain novoAtivo = new AtivoVariavelDomain();
        novoAtivo.setTicket(ticket);
        novoAtivo.setNome(ativo.getNome().trim());
        novoAtivo.setTipo(ativo.getTipo());
        return gateway.salvar(novoAtivo);
    }

    private String normalizarTicket(String ticket) {
        if (ticket == null
                || ticket.isBlank()
                || ticket.trim().length() > 32
                || !ticket.trim().matches("[a-zA-Z0-9.\\-]+")) {
            throw new BadRequestException("Informe um ticket válido");
        }
        return ticket.trim().toUpperCase(Locale.ROOT);
    }
}
