package com.quantia.application.usecase.cotacao.implementation;

import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.application.usecase.PrecoValidator;
import com.quantia.application.usecase.brapi.BrapiConsultaAtivoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CotacaoDomain;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class CotacaoMercadoUseCaseImpl implements CotacaoUseCase {

    private final BrapiConsultaAtivoUseCase brapiConsulta;

    private final CotacaoMercadoGateway gateway;

    public CotacaoMercadoUseCaseImpl(BrapiConsultaAtivoUseCase brapiConsulta, CotacaoMercadoGateway gateway) {
        this.brapiConsulta = brapiConsulta;
        this.gateway = gateway;
    }

    @Override
    public CotacaoDomain consultaCotacao(String ticket) {
        String codigo = ticket(ticket);
        var brapiDomain = brapiConsulta.consulta(codigo);
        if (brapiDomain == null || !codigo.equalsIgnoreCase(brapiDomain.getAtivo())
                || !PrecoValidator.valido(brapiDomain.getValorAtual(), 4, 15) || brapiDomain.getData() == null) {
            throw new ResourceNotFoundException("Cotação indisponível na Brapi para " + codigo);
        }
        return new CotacaoDomain(brapiDomain.getAtivo(), brapiDomain.getValorAtual(), brapiDomain.getData(), "BRAPI");
    }

    @Override
    public CotacaoDomain consultarUltima(String ticket) {
        return gateway.consultarUltima(ticket(ticket))
                .orElseThrow(() -> new ResourceNotFoundException("Cotação não encontrada"));
    }

    @Override
    public CotacaoDomain registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte) {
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
        if (ticket == null || ticket.isBlank() || ticket.trim().length() > 32 || !ticket.trim().matches("[a-zA-Z0-9.\\-]+")) {
            throw new BadRequestException("Informe um ticket válido");
        }
        return ticket.trim().toUpperCase(Locale.ROOT);
    }
}
