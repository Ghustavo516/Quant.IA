package com.quantia.infrastructure.config;

import com.quantia.infrastructure.ai.tools.CarteiraTools;
import com.quantia.infrastructure.ai.tools.AtivoTools;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.ChatClient;


/**Responsavel por dar instruções gerais, ferramentas e componentes para a IA*/

@Configuration
public class AiConfiguration {

    @Bean
    public ChatMemory chatMemory(){
        return MessageWindowChatMemory.builder().build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ChatMemory chatMemory,
                                 CarteiraTools carteiraTools,
                                 AtivoTools ativoTools){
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

                          CONTEXTO DE CARTEIRA E ATIVO:
                           - Reutilize a carteira mencionada nas mensagens anteriores quando ela for inequívoca.
                           - Nunca escolha uma carteira automaticamente apenas porque o usuário possui uma única carteira.
                           - Se nenhuma carteira estiver explícita na mensagem atual ou no contexto da conversa, pergunte qual deve ser usada.
                           - Se houver mais de uma possibilidade no contexto, pergunte qual deve ser usada.
                           - Identifique se o ativo é renda variável ou renda fixa pelo nome, ticker e demais dados informados.
                           - Nunca invente tipo, indexador, taxa ou vencimento. Pergunte quando não for possível inferir com segurança.

                          CONFIRMAÇÃO:
                           - Ferramentas de escrita apenas preparam uma operação pendente.
                           - Informe ao usuário o resumo retornado pela ferramenta e aguarde a resposta dele.
                           - Nunca diga que a operação foi concluída antes do retorno de confirmação do sistema.
    
                          Não afirme que uma operação foi concluída
                          se ela ainda não foi executada.
                """)
                .defaultTools(carteiraTools, ativoTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
