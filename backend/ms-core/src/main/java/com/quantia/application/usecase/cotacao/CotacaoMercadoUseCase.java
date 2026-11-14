package com.quantia.application.usecase.cotacao;

import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.application.usecase.PrecoValidator;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.Cotacao;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class CotacaoMercadoUseCase {

    private final CotacaoMercadoGateway gateway;

    public CotacaoMercadoUseCase(CotacaoMercadoGateway gateway) {
        this.gateway = gateway;
    }

    public Cotacao consultarUltima(String ticket) {
        return gateway.consultarUltima(ticket(ticket))
                .orElseThrow(() -> new ResourceNotFoundException("Cotação não encontrada"));
    }

    public Cotacao registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte) {
        if (!PrecoValidator.valido(preco, 4, 15) || fonte == null || fonte.isBlank() || fonte.trim().length() > 255) {
            throw new BadRequestException("Informe preço e fonte válidos");
        }
        LocalDateTime dataCotacao = (data == null ? LocalDateTime.now() : data).truncatedTo(ChronoUnit.MICROS);
        if (dataCotacao.isAfter(LocalDateTime.now().plusMinutes(1))) {
            throw new BadRequestException("Data da cotação não pode estar no futuro");
        }
        return gateway.registrar(ticket(ticket), preco, dataCotacao, fonte.trim());
    }

    private String ticket(String ticket) {
        if (ticket == null || ticket.isBlank()) {
            throw new BadRequestException("Informe o ticket do ativo");
        }
        return ticket.trim().toUpperCase(Locale.ROOT);
    }
}
