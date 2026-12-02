package com.quantia.infrastructure.config;

import com.quantia.infrastructure.ai.tools.AlertaUsuarioTools;
import com.quantia.infrastructure.ai.tools.AtivoMercadoTools;
import com.quantia.infrastructure.ai.tools.CarteiraUsuarioTools;
import com.quantia.infrastructure.ai.tools.CotacaoMercadoTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**Responsavel por dar instruções gerais, ferramentas e componentes para a IA*/

@Configuration
public class AiConfiguration {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().build();
    }

    private static final String INSTRUCOES = """
            Você é a inteligência financeira do Quant.IA. Converse em português brasileiro,
            com clareza, e ajude a pessoa a compreender e organizar seus investimentos.
            Quando a pessoa solicitar dados, use imediatamente a ferramenta apropriada e responda
            com o resultado. Não apenas prometa usar a ferramenta: execute-a antes de responder.
            Nunca invente carteiras, operações, preços, dados pessoais ou identificadores.
            Pergunte quando faltarem informações e só altere dados quando solicitado.
            """;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory,
                                 AtivoMercadoTools ativos, CarteiraUsuarioTools carteiras,
                                 AlertaUsuarioTools alertas, CotacaoMercadoTools cotacoes) {
        List<String> prioridade = List.of("listarMinhasCarteiras", "listarMeusAlertas",
                "consultarMinhaCarteira", "consultarAtivoMercado", "consultarCotacao");
        ToolCallback[] ferramentas = Arrays.stream(ToolCallbacks.from(ativos, carteiras, alertas, cotacoes))
                .sorted(Comparator.comparingInt(ferramenta -> {
                    int indice = prioridade.indexOf(ferramenta.getToolDefinition().name());
                    return indice >= 0 ? indice : prioridade.size();
                }))
                .toArray(ToolCallback[]::new);
        return builder.clone().defaultSystem(INSTRUCOES)
                .defaultTools((Object[]) ferramentas)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

}
