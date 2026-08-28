package com.tracker.deepvalue.infrastructure.client.brapi.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthHeaderInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {

        String token = gerarOuRecuperarToken();

        template.header("Authorization", "Bearer " + token);
        template.header("Content-Type", "application/json");
        template.header("Accept", "application/json");
    }

    private String gerarOuRecuperarToken() {

        return "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
    }
}
