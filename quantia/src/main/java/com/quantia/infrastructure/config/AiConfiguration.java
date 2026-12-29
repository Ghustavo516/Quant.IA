package com.quantia.infrastructure.config;

import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import com.quantia.entrypoint.ai.tools.AtivoMercadoTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;
import com.quantia.infrastructure.ai.RegistroFerramentas;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.support.ToolCallbacks;
import java.util.Arrays;

@Configuration
public class AiConfiguration {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, AtivoMercadoTools ativos, CarteiraUsuarioTools carteiras,
            AlertaUsuarioTools alertas, CotacaoMercadoTools cotacoes) {
        return builder.defaultToolCallbacks(Arrays.stream(ToolCallbacks.from(ativos, carteiras, alertas, cotacoes))
                .map(RegistroFerramentas::verificar).toList()).build();
    }
}
