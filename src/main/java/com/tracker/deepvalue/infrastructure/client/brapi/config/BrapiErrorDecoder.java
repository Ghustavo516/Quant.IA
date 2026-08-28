package com.tracker.deepvalue.infrastructure.client.brapi.config;

import feign.Response;
import feign.codec.ErrorDecoder;

public class BrapiErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        return switch (response.status()) {
            case 404 -> new RuntimeException("Ativo não encontrado na API externa.");
            case 429 -> new RuntimeException("Limite de requisições excedido (Too Many Requests).");
            case 500, 502, 503, 504 -> new RuntimeException("A API externa está fora do ar.");
            default -> defaultErrorDecoder.decode(methodKey, response);
        };
    }
}