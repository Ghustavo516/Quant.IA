package com.quantia.infrastructure.client.brapi;

import com.quantia.application.port.output.BrapiPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BrapiClient implements BrapiPort {

    private final RestClient restClient;

    public BrapiClient(RestClient.Builder builder,
                       @Value("${brapi.url}") String url,
                       @Value("${brapi.token}") String token){

        this.restClient = builder.baseUrl(url)
                .defaultHeaders(headers -> headers.setBearerAuth(token))
                .build();
    }

    @Override
    public String consultaByAtivo(String ativo) {
        return restClient.get()
                .uri("/api/quote/{ticket}", ativo)
                .retrieve()
                .body(String.class);
    }
}
