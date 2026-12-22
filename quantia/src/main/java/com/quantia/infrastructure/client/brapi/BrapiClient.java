package com.quantia.infrastructure.client.brapi;

import com.quantia.application.port.output.MercadoPort;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.client.brapi.dto.BrapiBuscaResponseDto;
import com.quantia.infrastructure.client.brapi.dto.BrapiResponseDto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Component
public class BrapiClient implements MercadoPort {

    private final RestClient restClient;

    private final LinkedHashMap<String, Busca> buscas = new LinkedHashMap<>(16, 0.75f, true);

    private synchronized List<AtivoEncontradoDomain> buscarCache(String chave) {
        long agora = System.currentTimeMillis();
        buscas.values().removeIf(busca -> agora - busca.criadaEm() >= 600_000);
        Busca busca = buscas.get(chave);
        return busca == null ? null : busca.ativos();
    }

    private synchronized void guardarCache(String chave, List<AtivoEncontradoDomain> ativos) {
        buscas.put(chave, new Busca(List.copyOf(ativos), System.currentTimeMillis()));
        while (buscas.size() > 200) {
            buscas.remove(buscas.keySet().iterator().next());
        }
    }

    private record Busca(List<AtivoEncontradoDomain> ativos, long criadaEm) {}

    public BrapiClient(RestClient.Builder builder,
                       @Value("${brapi.url}") String url,
                       @Value("${brapi.token}") String token) {

        this.restClient = builder.baseUrl(url).defaultHeaders(
                            headers -> {
                                if (token != null && !token.isBlank()) {
                                    headers.setBearerAuth(token);
                                }
                            })
                        .build();
    }

    @Override
    public CotacaoDomain consultarAtivo(String ativo) {
        BrapiResponseDto response = restClient.get()
                        .uri("/api/quote/{ticket}", ativo)
                        .retrieve().body(BrapiResponseDto.class);

        if (response == null
                || response.results() == null
                || response.results().isEmpty()
                || response.results().getFirst() == null) {
            return null;
        }
        var cotacao = response.results().getFirst();
        return new CotacaoDomain(
                cotacao.symbol(),
                cotacao.regularMarketPrice(),
                cotacao.regularMarketTime() == null ? null : Date.from(cotacao.regularMarketTime()),
                "BRAPI");
    }

    @Override
    public List<AtivoEncontradoDomain> buscarAtivos(String termo) {
        if (termo == null || termo.isBlank()) {
            return List.of();
        }
        String chave = termo.strip().toUpperCase(Locale.ROOT);
        List<AtivoEncontradoDomain> cache = buscarCache(chave);
        if (cache != null) {
            return cache;
        }
        BrapiBuscaResponseDto response =
                restClient.get().uri(builder ->
                        builder.path("/api/quote/list")
                                .queryParam("search", termo)
                                .queryParam("limit", 50)
                                .build())
                        .retrieve()
                        .body(BrapiBuscaResponseDto.class);
        if (response == null || response.stocks() == null) {
            return List.of();
        }
        List<AtivoEncontradoDomain> ativos =
                response.stocks().stream()
                        .filter(Objects::nonNull)
                        .filter(ativo -> ativo.stock() != null && ativo.name() != null)
                        .map(ativo -> new AtivoEncontradoDomain(ativo.stock(), ativo.name()))
                        .toList();
        guardarCache(chave, ativos);
        return ativos;
    }
}
