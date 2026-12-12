package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.infrastructure.config.AiConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private static final Logger log = LoggerFactory.getLogger(SpringAiConversationAdapter.class);

    private final SessoesConversa sessoes;

    private final ChatClient chatClient;

    private final ChatMemory chatMemory;

    private final List<ToolCallback> ferramentas;

    public SpringAiConversationAdapter(ChatClient chatClient, ChatMemory chatMemory, List<ToolCallback> ferramentas) {
        this(chatClient, chatMemory, ferramentas, new SessoesConversa(200, 30));
    }

    @Autowired
    public SpringAiConversationAdapter(ChatClient chatClient, ChatMemory chatMemory,
                                       @Qualifier("ferramentasDoChat") List<ToolCallback> ferramentas,
                                       SessoesConversa sessoes) {
        this.sessoes = sessoes;
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
        this.ferramentas = List.copyOf(ferramentas);
    }

    @Override
    public String conversation(Long usuarioId, Long chatId, String message) {

        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException("Usuário não identificado");
        }
        if (message == null || message.isBlank()) {
            return "Pode me contar o que você quer fazer?";
        }
        if (message.length() > 16000) {
            return "Sua mensagem ficou muito longa. Envie em partes menores para eu acompanhar os detalhes.";
        }
        String conversationId = "telegram:" + chatId + ":usuario:" + usuarioId;
        var historico = List.copyOf(chatMemory.get(conversationId));
        var estado = sessoes.obter(conversationId);

        RegistroFerramentas registro = new RegistroFerramentas();
        long inicioModelo = System.nanoTime();
        String resposta;
        try {
            resposta = consultarModelo(usuarioId, conversationId, message, registro, estado);
        } catch (RuntimeException exception) {
            log.warn("Falha na interpretação da conversa: {}", exception.getClass().getSimpleName());
            resposta = registro.resultados().isEmpty()
                    ? "Não consegui interpretar esse pedido agora. Pode explicar de outra forma?"
                    : registro.resultados().stream().map(ResultadoFerramenta::mensagem).distinct().collect(Collectors.joining("\n\n"));
            substituirHistorico(conversationId, message, resposta, historico);
            return resposta;
        }
        log.info("Conversa processada: modeloMs={}, ferramentas={}, sucessos={}",
                (System.nanoTime() - inicioModelo) / 1_000_000, registro.resultados().size(),
                registro.resultados().stream().filter(r -> r.status() == ResultadoFerramenta.Status.SUCESSO).count());
        if (!registro.resultados().isEmpty()) {
            String comprovada = registro.resultados().stream().map(ResultadoFerramenta::mensagem)
                    .distinct().collect(Collectors.joining("\n\n"));
            substituirHistorico(conversationId, message, comprovada, historico);
            return comprovada;
        }
        return resposta;
    }

    private String consultarModelo(Long usuarioId, String conversationId, String message, RegistroFerramentas registro,
                                   EstadoConversa estado) {
        var response = chatClient.prompt()
                .system(AiConfiguration.INSTRUCOES + "\nHoje é " + LocalDate.now() + ".\n" + estado.contexto())
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .toolCallbacks(ferramentas.toArray(ToolCallback[]::new))
                .toolContext(Map.of("usuarioId", usuarioId, "conversationId", conversationId,
                        "registroFerramentas", registro, "mensagemUsuario", message,
                        "estadoConversa", estado))
                .call().chatResponse();

        if (response == null) {
            return "Não foi possível obter uma resposta agora. Tente novamente.";
        }
        var uso = response.getMetadata().getUsage();
        if (uso != null) {
            log.info("Uso do modelo: tokensEntrada={}, tokensSaida={}", uso.getPromptTokens(), uso.getCompletionTokens());
        }
        String resposta = response.getResults().stream()
                .map(result -> result.getOutput().getText())
                .filter(Objects::nonNull)
                .filter(texto -> !texto.isBlank())
                .collect(Collectors.joining("\n\n"));
        return resposta.isBlank() ? "Não foi possível obter uma resposta agora. Tente novamente." : resposta;
    }

    private void substituirHistorico(String conversationId, String mensagem, String resposta,
                                     List<Message> historicoAnterior) {
        // Descarta somente a rodada gerada: fatos anteriores continuam disponíveis.
        chatMemory.clear(conversationId);
        if (!historicoAnterior.isEmpty()) {
            chatMemory.add(conversationId, historicoAnterior);
        }
        chatMemory.add(conversationId, List.of(new UserMessage(mensagem), new AssistantMessage(resposta)));
    }

}
