package com.quantia.infrastructure.client.mercado;

import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.ValidadorPreco;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.FechamentoDomain;
import com.quantia.infrastructure.client.brapi.BrapiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Seleciona provedores por mercado sem converter moedas nem inventar códigos. */
@Component
@Primary
public class MercadoClient implements MercadoPort {

    private static final Logger log = LoggerFactory.getLogger(MercadoClient.class);
    private final BrapiClient brapi;
    private final YahooFinanceClient yahoo;

    public MercadoClient(BrapiClient brapi, YahooFinanceClient yahoo) {
        this.brapi = brapi;
        this.yahoo = yahoo;
    }

    @Override
    public CotacaoDomain consultarAtivo(String ativo) {
        String codigo = YahooFinanceClient.codigoLocal(ativo.toUpperCase(Locale.ROOT));
        if (codigo.matches("[A-Z][A-Z0-9]{3}[0-9]{1,2}F?")) {
            try {
                CotacaoDomain cotacao = brapi.consultarAtivo(codigo);
                if (cotacao != null && codigo.equalsIgnoreCase(cotacao.getAtivo())
                        && ValidadorPreco.valido(cotacao.getPreco(), 4, 15) && cotacao.getData() != null
                        && !cotacao.getData().toInstant().isAfter(Instant.now().plusSeconds(300))
                        && "BRL".equals(cotacao.getMoeda())) {
                    return cotacao;
                }
            } catch (RestClientException | ResourceNotFoundException exception) {
                log.debug("Cotação B3 indisponível na Brapi; consultando Yahoo Finance: {}", codigo);
            }
        }
        return yahoo.consultarAtivo(codigo);
    }

    @Override
    public List<AtivoEncontradoDomain> buscarAtivos(String termo) {
        if (termo == null || termo.isBlank() || termo.length() > 120) {
            return List.of();
        }
        String busca = Normalizer.normalize(termo.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        List<AtivoEncontradoDomain> brasileiros = List.of();
        RuntimeException falhaBrapi = null;
        try {
            brasileiros = brapi.buscarAtivos(busca);
        } catch (RestClientException exception) {
            falhaBrapi = exception;
        }
        try {
            var todos = new ArrayList<>(brasileiros);
            todos.addAll(yahoo.buscarAtivos(busca));
            return semFracionariosDuplicados(todos);
        } catch (RestClientException exception) {
            if (!brasileiros.isEmpty()) {
                return semFracionariosDuplicados(brasileiros);
            }
            if (falhaBrapi != null) {
                exception.addSuppressed(falhaBrapi);
            }
            throw exception;
        }
    }

    @Override
    public FechamentoDomain consultarFechamento(String ativo, LocalDate data) {
        return yahoo.consultarFechamento(ativo, data);
    }

    private static List<AtivoEncontradoDomain> semFracionariosDuplicados(List<AtivoEncontradoDomain> ativos) {
        var unicos = new LinkedHashMap<String, AtivoEncontradoDomain>();
        for (var ativo : ativos) {
            if (ativo != null && ativo.ticket() != null && ativo.nome() != null) {
                String codigo = YahooFinanceClient.codigoLocal(ativo.ticket().toUpperCase(Locale.ROOT));
                unicos.putIfAbsent(codigo, new AtivoEncontradoDomain(codigo, ativo.nome(), ativo.bolsa(), ativo.setor(), ativo.fonte(), ativo.tipo()));
            }
        }
        return unicos.values().stream().filter(a -> !a.ticket().matches("[A-Z][A-Z0-9]{3}[0-9]{1,2}F")
                || !unicos.containsKey(a.ticket().substring(0, a.ticket().length() - 1))).toList();
    }
}
