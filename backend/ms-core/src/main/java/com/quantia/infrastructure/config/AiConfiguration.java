package com.quantia.infrastructure.config;

import com.quantia.infrastructure.ai.FerramentaMonitorada;
import com.quantia.infrastructure.ai.MemoriaTemporaria;
import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import com.quantia.entrypoint.ai.tools.AtivoMercadoTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;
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
import java.util.List;

/**
 * Responsavel por dar instruções gerais, ferramentas e componentes para a IA
 */

@Configuration
public class AiConfiguration {

    @Bean
    public ChatMemory chatMemory(@Value("${quantia.ia.memoria.max-mensagens:12}") int maxMensagens,
                                 @Value("${quantia.ia.memoria.max-conversas:200}") int maxConversas,
                                 @Value("${quantia.ia.memoria.ttl-minutos:30}") long ttlMinutos,
                                 @Value("${quantia.ia.memoria.max-caracteres:8000}") int maxCaracteres) {

        return MessageWindowChatMemory.builder().maxMessages(maxMensagens)
                .chatMemoryRepository(new MemoriaTemporaria(maxConversas,
                        Duration.ofMinutes(ttlMinutos), Clock.systemUTC(), maxCaracteres)).build();
    }

    public static final String INSTRUCOES = """
            Você é a inteligência financeira do Quant.IA. Converse em português brasileiro,
            com clareza, e ajude a pessoa a compreender e organizar seus investimentos.
            Quando a pessoa solicitar dados, use imediatamente a ferramenta apropriada e responda
            com o resultado. Não apenas prometa usar a ferramenta: execute-a antes de responder.
            Nunca invente carteiras, operações, preços, dados pessoais ou identificadores.
            Ao consultar cotação, passe à ferramenta o nome ou ticker exatamente como
            a pessoa informou; não adivinhe o código de negociação.
            Pergunte quando faltarem informações e só altere dados quando solicitado.
            Para todo pedido explícito de criação de carteira, chame criarCarteira. Se não houver
            nome, omita o parâmetro nome e use a pergunta retornada pela ferramenta.
            Se houver uma carteira pendente e a pessoa responder com um nome, chame criarCarteira
            com esse nome. Não trate a resposta como conversa genérica.
            Para excluir carteira, renomear carteira ou cancelar alerta, execute a ferramenta
            correspondente usando o ID informado. Nunca confirme a alteração só com texto do modelo.
            Para registrar compra ou venda, chame registrarLancamentoCarteira em cada operação
            solicitada, com os dados disponíveis; não combine compra e venda em uma única chamada.
            Interprete "comprei" como uma compra a registrar quando a pessoa pedir para registrar
            essa operação. Guarde ticker e tipo informados e complete os demais campos nas respostas
            seguintes; ao receber cada dado, chame a ferramenta novamente.
            Depois de cada chamada, use o resultado retornado para informar o que foi concluído.
            Acompanhe referências ao ativo e à carteira selecionados no estado da conversa.
            Resolva carteiras pelo nome usando ferramentas, sem exigir que a pessoa saiba IDs.
            Não transforme uma mudança de assunto, saudação ou cancelamento em nome de carteira.
            Para operações com dados incompletos, chame a ferramenta com os campos conhecidos;
            não invente quantidade, preço, carteira, ticker ou data. Preserve a data informada.
            Pedidos compostos precisam ter cada etapa verificada e falhas explicitadas.
            Compra e venda aqui significam registro na carteira, não execução em uma corretora.
            Explique investimentos de forma precisa, sem prometer ganhos nem apresentar
            estimativas como certezas. Renda fixa não garante retorno predeterminado nem
            risco sempre menor: o rendimento pode depender de índices e o preço pode cair
            se o título for vendido antes do vencimento. Cite essas condições quando forem
            relevantes. Em perguntas simples, responda brevemente, respeitando o nível de
            detalhe solicitado.
            """;

    @Bean
    public List<ToolCallback> ferramentasDoChat(AtivoMercadoTools ativos, CarteiraUsuarioTools carteiras,
                                                AlertaUsuarioTools alertas, CotacaoMercadoTools cotacoes) {
        return Arrays.stream(ToolCallbacks.from(ativos, carteiras, alertas, cotacoes))
                .map(ferramenta -> (ToolCallback) new FerramentaMonitorada(ferramenta)).toList();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder.clone().defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

}
