package com.quantia.application.usecase.cotacao.implementation;

import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.ValidadorPreco;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CotacaoDomain;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class CotacaoMercadoUseCaseImpl implements CotacaoMercadoUseCase {

    private final MercadoPort mercado;

    private final CotacaoMercadoGateway gateway;

    public CotacaoMercadoUseCaseImpl(MercadoPort mercado, CotacaoMercadoGateway gateway) {
        this.mercado = mercado;
        this.gateway = gateway;
    }

    @Override
    public CotacaoDomain consultarCotacao(String ticket) {
        String codigo = ticket(ticket);
        var cotacao = mercado.consultarAtivo(codigo);
        if (cotacao == null || !codigo.equalsIgnoreCase(cotacao.getAtivo())
                || !ValidadorPreco.valido(cotacao.getPreco(), 4, 15) || cotacao.getData() == null
                || cotacao.getData().toInstant().isAfter(java.time.Instant.now().plusSeconds(300))
                || cotacao.getMoeda() == null || cotacao.getFonte() == null || cotacao.getFonte().isBlank()) {
            throw new ResourceNotFoundException("Cotação indisponível para " + codigo);
        }
        return cotacao;
    }

    @Override
    public CotacaoDomain consultarUltima(String ticket) {
        return gateway.consultarUltima(ticket(ticket))
                .orElseThrow(() -> new ResourceNotFoundException("Cotação não encontrada"));
    }

    @Override
    public CotacaoDomain registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte) {
        if (!ValidadorPreco.valido(preco, 4, 15) || fonte == null || fonte.isBlank() || fonte.trim().length() > 255) {
            throw new BadRequestException("Informe preço e fonte válidos");
        }
        LocalDateTime dataCotacao = (data == null ? LocalDateTime.now() : data).truncatedTo(ChronoUnit.MICROS);
        if (dataCotacao.isAfter(LocalDateTime.now().plusMinutes(1))) {
            throw new BadRequestException("Data da cotação não pode estar no futuro");
        }
        return gateway.registrar(ticket(ticket), preco, dataCotacao, fonte.trim());
    }

    @Override
    public CotacaoDomain registrarComMoeda(String ticket, BigDecimal preco, LocalDateTime data, String fonte, String moeda) {
        if (moeda == null || !moeda.matches("[A-Z]{3}")) {
            throw new BadRequestException("Informe uma moeda válida");
        }
        try {
            java.util.Currency.getInstance(moeda);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Informe uma moeda válida");
        }
        if (!ValidadorPreco.valido(preco, 4, 15) || fonte == null || fonte.isBlank() || fonte.length() > 255) {
            throw new BadRequestException("Informe preço e fonte válidos");
        }
        LocalDateTime instante = (data == null ? LocalDateTime.now() : data).truncatedTo(ChronoUnit.MICROS);
        if (instante.isAfter(LocalDateTime.now().plusMinutes(1))) {
            throw new BadRequestException("Data da cotação não pode estar no futuro");
        }
        return gateway.registrar(ticket(ticket), preco, instante, fonte.trim(), moeda);
    }

    private String ticket(String ticket) {
        if (ticket == null || ticket.isBlank() || ticket.trim().length() > 32
                || !ticket.trim().matches("\\^?[a-zA-Z0-9.\\-]+")) {
            throw new BadRequestException("Informe um ticket válido");
        }
        String normalizado = ticket.trim().toUpperCase(Locale.ROOT);
        return normalizado.matches("[A-Z][A-Z0-9]{3}[0-9]{1,2}F?\\.SA")
            ? normalizado.substring(0, normalizado.length() - 3) : normalizado;
    }
}
