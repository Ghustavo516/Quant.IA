package com.quantia.infrastructure.client.brapi;

import com.quantia.application.port.output.BrapiPort;
import com.quantia.domain.model.BrapiDomain;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.infrastructure.client.brapi.dto.BrapiResponseDto;
import com.quantia.infrastructure.client.brapi.dto.BrapiBuscaResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class BrapiClient implements BrapiPort {

    private final RestClient restClient;
    private final BrapiMapper mapper;

    public BrapiClient(RestClient.Builder builder,
                       @Value("${brapi.url}") String url,
                       @Value("${brapi.token}") String token,
                       BrapiMapper mapper){

        this.mapper = mapper;
        this.restClient = builder.baseUrl(url)
                .defaultHeaders(headers -> {
                    if (token != null && !token.isBlank()) {
                        headers.setBearerAuth(token);
                    }
                })
                .build();
    }

    @Override
    public BrapiDomain consultaByAtivo(String ativo) {
        BrapiResponseDto response = restClient.get()
                .uri("/api/quote/{ticket}", ativo)
                .retrieve()
                .body(BrapiResponseDto.class);

        return mapper.toDomain(response);
    }

    @Override
    public List<AtivoEncontradoDomain> buscarAtivos(String termo) {
        BrapiBuscaResponseDto response = restClient.get()
                .uri(builder -> builder.path("/api/quote/list")
                        .queryParam("search", termo).queryParam("limit", 50).build())
                .retrieve()
                .body(BrapiBuscaResponseDto.class);
        if (response == null || response.stocks() == null) {
            return List.of();
        }
        return response.stocks().stream()
                .filter(ativo -> ativo.stock() != null && ativo.name() != null)
                .map(ativo -> new AtivoEncontradoDomain(ativo.stock(), ativo.name()))
                .toList();
    }
}
