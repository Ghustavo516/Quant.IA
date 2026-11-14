package com.quantia.application.usecase.ativo;

import com.quantia.application.gateway.AtivoMercadoGateway;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class AtivoMercadoUseCase {

    private final AtivoMercadoGateway gateway;

    public AtivoMercadoUseCase(AtivoMercadoGateway gateway) {
        this.gateway = gateway;
    }

    public List<AtivoVariavel> listar() {
        return gateway.listar();
    }

    public AtivoVariavel buscar(String ticket) {
        return gateway.buscarPorTicket(normalizarTicket(ticket))
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
    }

    public AtivoVariavel cadastrar(AtivoVariavel ativo) {
        if (ativo == null || ativo.getNome() == null || ativo.getNome().isBlank() || ativo.getTipo() == null) {
            throw new BadRequestException("Informe nome, ticket e tipo do ativo");
        }
        String ticket = normalizarTicket(ativo.getTicket());
        if (gateway.buscarPorTicket(ticket).isPresent()) {
            throw new BadRequestException("Já existe um ativo com este ticket");
        }
        AtivoVariavel novoAtivo = new AtivoVariavel();
        novoAtivo.setTicket(ticket);
        novoAtivo.setNome(ativo.getNome().trim());
        novoAtivo.setTipo(ativo.getTipo());
        return gateway.salvar(novoAtivo);
    }

    private String normalizarTicket(String ticket) {
        if (ticket == null || ticket.isBlank() || ticket.trim().length() > 32) {
            throw new BadRequestException("Informe um ticket válido");
        }
        return ticket.trim().toUpperCase(Locale.ROOT);
    }
}
