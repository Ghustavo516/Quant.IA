package com.quantia.infrastructure.config;

import com.quantia.infrastructure.ai.FerramentaMonitorada;
import com.quantia.infrastructure.ai.FerramentasDoChat;
import com.quantia.infrastructure.ai.MemoriaTemporaria;
import com.quantia.infrastructure.ai.tools.AlertaUsuarioTools;
import com.quantia.infrastructure.ai.tools.AtivoMercadoTools;
import com.quantia.infrastructure.ai.tools.CarteiraUsuarioTools;
import com.quantia.infrastructure.ai.tools.CotacaoMercadoTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**Responsavel por dar instruções gerais, ferramentas e componentes para a IA*/

@Configuration
public class AiConfiguration {

    @Bean
    public ChatMemory chatMemory(@Value("${quantia.ia.memoria.max-mensagens:12}") int maxMensagens,
                                 @Value("${quantia.ia.memoria.max-conversas:200}") int maxConversas,
                                 @Value("${quantia.ia.memoria.ttl-minutos:30}") long ttlMinutos) {
        return MessageWindowChatMemory.builder().maxMessages(maxMensagens)
                .chatMemoryRepository(new MemoriaTemporaria(maxConversas,
                        Duration.ofMinutes(ttlMinutos), Clock.systemUTC())).build();
    }

    private static final String INSTRUCOES = """
            Você é a inteligência financeira do Quant.IA. Converse em português brasileiro,
            com clareza, e ajude a pessoa a compreender e organizar seus investimentos.
            Quando a pessoa solicitar dados, use imediatamente a ferramenta apropriada e responda
            com o resultado. Não apenas prometa usar a ferramenta: execute-a antes de responder.
            Nunca invente carteiras, operações, preços, dados pessoais ou identificadores.
            Ao consultar cotação, passe à ferramenta o nome ou ticker exatamente como
            a pessoa informou; não adivinhe o código de negociação.
            Pergunte quando faltarem informações e só altere dados quando solicitado.
            Explique investimentos de forma precisa, sem prometer ganhos nem apresentar
            estimativas como certezas. Renda fixa não garante retorno predeterminado nem
            risco sempre menor: o rendimento pode depender de índices e o preço pode cair
            se o título for vendido antes do vencimento. Cite essas condições quando forem
            relevantes. Em perguntas simples, responda brevemente, respeitando o nível de
            detalhe solicitado.
            """;

    @Bean
    public FerramentasDoChat ferramentasDoChat(AtivoMercadoTools ativos, CarteiraUsuarioTools carteiras,
                                              AlertaUsuarioTools alertas, CotacaoMercadoTools cotacoes) {
        List<String> prioridade = List.of("listarMinhasCarteiras", "listarMeusAlertas",
                "consultarMinhaCarteira", "consultarAtivoMercado", "consultarCotacao");

        ToolCallback[] ferramentas = Arrays.stream(ToolCallbacks.from(ativos, carteiras, alertas, cotacoes))
                .sorted(Comparator.comparingInt(ferramenta -> {
                    int indice = prioridade.indexOf(ferramenta.getToolDefinition().name());
                    return indice >= 0 ? indice : prioridade.size();
                })).map(FerramentaMonitorada::new).toArray(ToolCallback[]::new);

        return new FerramentasDoChat(ferramentas);
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder.clone().defaultSystem(INSTRUCOES)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

}
