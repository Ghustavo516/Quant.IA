package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse;
import org.springframework.ai.model.tool.ToolCallLimitExceededException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private static final Logger log = LoggerFactory.getLogger(SpringAiConversationAdapter.class);
    private static final String SEM_RESPOSTA = "Não foi possível obter uma resposta agora. Tente novamente.";
    private static final String LIMITE_ATINGIDO = "Parei esta tarefa porque ela exigiu chamadas demais. Confira o que já foi concluído.";
    private static final String INSTRUCOES = """
            Você é o assistente financeiro do Quant.IA. Responda em português brasileiro e seja breve.
            Para explicações simples, use até três frases. Amplie quando a pessoa pedir detalhes.
            Quando alguém pedir uma consulta ou alteração, chame a ferramenta correspondente antes de responder.
            O histórico descreve pedidos anteriores. Cada novo pedido de alteração exige nova chamada de ferramenta.
            Emita a chamada de função. Nunca simule sua execução com texto, mesmo que já tenha executado uma ação parecida.
            Só altere dados com pedido explícito. Preserve os nomes, tickers, valores, IDs e datas informados.
            Para renomear carteira, excluir carteira ou cancelar alerta, chame renomearMinhaCarteira,
            excluirMinhaCarteira ou cancelarMeuAlerta com o ID informado.
            Se a pessoa pedir para criar uma carteira sem nome, chame criarCarteira sem nome. Quando responder com o nome,
            chame a ferramenta novamente. Se mudar de assunto, siga o novo pedido.
            Para registrar compra, venda ou adicionar ativo à carteira, chame registrarLancamentoCarteira
            uma vez por operação, mesmo que faltem dados. Use ENTRADA para compra e SAIDA para venda.
            Se houver um lançamento pendente e a pessoa enviar dados complementares, chame registrarLancamentoCarteira
            novamente para completar o lançamento. Passe nomes no argumento nomeCarteira e IDs numéricos
            no argumento carteiraId. Omita carteiraId quando o usuário só informar o nome.
            cadastrarAtivoMercado serve só para pedidos explícitos de cadastro no catálogo. Nunca use essa ferramenta
            para adicionar ativos à carteira. Nunca invente ticker, quantidade, preço, carteira ou data.
            Para cotações, passe o nome ou ticker exatamente como foi informado.
            Em pedidos com várias ações explícitas, solicite todas as chamadas cujos dados já estiverem disponíveis na mesma rodada.
            Compras e vendas são registros de carteira. Explique investimentos sem prometer retornos.
            """;

    private final ChatClient chatClient;
    private final SessoesConversa sessoes;

    public SpringAiConversationAdapter(ChatClient chatClient, SessoesConversa sessoes) {
        this.chatClient = chatClient;
        this.sessoes = sessoes;
    }

    @Override
    public String conversation(Long usuarioId, Long chatId, String mensagem) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException("Usuário não identificado");
        }
        if (mensagem == null || mensagem.isBlank()) {
            return "Pode me contar o que você quer fazer?";
        }
        if (mensagem.length() > 16000) {
            return "Sua mensagem ficou muito longa. Envie em partes menores para eu acompanhar os detalhes.";
        }

        var sessao = sessoes.obter("telegram:" + chatId + ":usuario:" + usuarioId);
        synchronized (sessao) {
            String resposta = responder(usuarioId, mensagem, sessao);
            sessao.registrar(mensagem, resposta);
            return resposta;
        }
    }

    private String responder(Long usuarioId, String mensagem, SessoesConversa.Sessao sessao) {
        long inicio = System.nanoTime();
        var resposta = chatClient.prompt()
                .system(INSTRUCOES + "Hoje: " + LocalDate.now() + ".\n" + sessao.estado().contexto())
                .messages(sessao.historico())
                .user(mensagem)
                .toolContext(Map.of("usuarioId", usuarioId, "estadoConversa", sessao.estado()))
                .call().chatResponse();
        if (resposta == null) {
            return SEM_RESPOSTA;
        }

        var uso = resposta.getMetadata().getUsage();
        log.info("Conversa processada: modeloMs={}, tokensEntrada={}, tokensSaida={}",
                (System.nanoTime() - inicio) / 1_000_000,
                uso == null ? null : uso.getPromptTokens(), uso == null ? null : uso.getCompletionTokens());
        String texto = resposta.getResults().stream().map(this::textoDaGeracao)
                .filter(Objects::nonNull).filter(t -> !t.isBlank()).distinct().collect(Collectors.joining("\n\n"));
        return texto.isBlank() ? SEM_RESPOSTA : texto;
    }

    private String textoDaGeracao(Generation geracao) {
        if (ToolCallLimitExceededException.FINISH_REASON.equals(geracao.getMetadata().getFinishReason())) {
            List<ToolResponse> parciais = geracao.getMetadata()
                    .getOrDefault(ToolCallLimitExceededException.METADATA_PARTIAL_TOOL_RESPONSES, List.of());
            String resultados = parciais.stream().map(ToolResponse::responseData).collect(Collectors.joining("\n\n"));
            return resultados.isBlank() ? LIMITE_ATINGIDO : resultados + "\n\n" + LIMITE_ATINGIDO;
        }
        return geracao.getOutput().getText();
    }
}
