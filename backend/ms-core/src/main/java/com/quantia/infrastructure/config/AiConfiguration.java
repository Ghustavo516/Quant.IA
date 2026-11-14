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

/**Responsavel por dar instruções gerais, ferramentas e componentes para a IA*/

@Configuration
public class AiConfiguration {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ChatMemory chatMemory,
                                 AtivoMercadoTools ativoMercadoTools,
                                 CarteiraUsuarioTools carteiraUsuarioTools,
                                 AlertaUsuarioTools alertaUsuarioTools,
                                 CotacaoMercadoTools cotacaoMercadoTools) {
        return builder.defaultSystem(
                """
                          Você é o assistente financeiro do Quantia.
                        
                          REGRAS DE IDIOMA:
                           - Responda sempre em português brasileiro (pt-BR).
                           - Nunca responda em inglês ou outros idiomas.
                           - Utilize linguagem natural, clara e objetiva.
                           - Mantenha nomes técnicos, tickers e códigos originais.
    
                          Ajude o usuário a gerenciar suas carteiras
                          e seus investimentos.
    
                          Utilize as ferramentas disponíveis para
                          consultar informações reais.
    
                          Nunca invente resultados de operações,
                          carteiras, preços ou identificadores.
    
                          Quando faltarem informações, pergunte
                          ao usuário.

                          Só altere ou exclua dados quando o usuário solicitar expressamente.

                """)
                .defaultTools(ativoMercadoTools, carteiraUsuarioTools, alertaUsuarioTools, cotacaoMercadoTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
