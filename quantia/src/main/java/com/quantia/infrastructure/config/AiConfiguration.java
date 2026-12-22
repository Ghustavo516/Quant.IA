package com.quantia.infrastructure.config;

import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import com.quantia.entrypoint.ai.tools.AtivoMercadoTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfiguration {

    @Bean
    ChatClient chatClient(
            ChatClient.Builder builder,
            AtivoMercadoTools ativos,
            CarteiraUsuarioTools carteiras,
            AlertaUsuarioTools alertas,
            CotacaoMercadoTools cotacoes) {
        return builder.defaultTools(ativos, carteiras, alertas, cotacoes).build();
    }
}
