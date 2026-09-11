package com.quantia.ms_usuario.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI msUsuarioOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MS Usuario")
                        .description("Microservico responsavel pelo gerenciamento de usuarios.")
                        .version("1.0.0")
                        .contact(new Contact().name("Quant.IA")))
                .servers(List.of(new Server().url("/usuario").description("Context path do MS Usuario")));
    }
}
