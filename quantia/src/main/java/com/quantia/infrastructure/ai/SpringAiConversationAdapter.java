package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.model.tool.ToolCallLimitExceededException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private static final Logger log = LoggerFactory.getLogger(SpringAiConversationAdapter.class);
    private static final String SEM_RESPOSTA =
            "Não foi possível obter uma resposta agora. Tente novamente.";
    private static final String LIMITE_ATINGIDO =
            "Parei esta tarefa porque ela exigiu chamadas demais. Confira o que já foi concluído.";
    private static final String INSTRUCOES =
            """
            Você é o assistente financeiro do Quant.IA. Responda em português brasileiro, em até três frases, \
            salvo pedido de detalhes. Não prometa retornos.
            Para perguntas conceituais ou exemplos hipotéticos, explique diretamente. Para consultar ou alterar \
            dados reais, chame a ferramenta correspondente. Nunca simule a execução em texto. Só altere dados \
            por pedido explícito. Uma operação anterior no histórico não atende um novo pedido.
            Preserve nomes, IDs, tickers, quantidades, preços e datas. Nunca invente valores. Em \
            consultarCotacao, use o argumento nomeOuTicker com o nome ou ticker como foi informado.
            Para criar uma carteira, chame criarCarteira mesmo sem nome. Se a pessoa responder com o nome, chame \
            a ferramenta novamente. Se mudar de assunto, siga o novo pedido.
            Para compras, vendas ou adições à carteira, chame registrarLancamentoCarteira uma vez por operação, \
            mesmo com dados parciais. Exemplo: “Quero adicionar PETR4 à carteira” chama com ticket=PETR4, sem \
            preencher os dados que faltam. Use ENTRADA para compra e SAIDA para venda. Continue um lançamento \
            pendente pela mesma ferramenta. Informe nomes em nomeCarteira e apenas IDs numéricos em carteiraId.
            Cadastrar no catálogo exige pedido explícito de cadastro. Para renomear ou excluir uma carteira ou \
            cancelar um alerta, use a ferramenta específica com o ID informado.
            Em alertas, “menos de 30” significa preço < 30 (MENOR), “mais de 30” significa preço > 30 (MAIOR), \
            “no máximo 30” significa MENOR_IGUAL e “no mínimo 30” significa MAIOR_IGUAL.
            Quando houver várias ações explícitas, chame na mesma rodada as ferramentas cujos dados já estiverem \
            disponíveis.
            Em lançamentos, passe sempre o ticker informado no argumento ticket. Copie a data quando informada. \
            Explique o risco e a liquidez em termos gerais. Para objetivos de curto prazo, destaque liquidez e \
            baixa volatilidade.
            Para alertas existentes, chame listarMeusAlertas e mantenha os valores retornados. Para preço do \
            ativo já selecionado no contexto, chame consultarCotacao omitindo nomeOuTicker.
            IPCA é calculado pelo IBGE. Tesouro IPCA+ combina a variação do índice com uma taxa contratada. \
            Venda antecipada pode gerar perdas.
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
            return "Sua mensagem ficou muito longa. Envie em partes menores para eu acompanhar os"
                    + " detalhes.";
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
        var resposta =
                chatClient
                        .prompt()
                        .system(
                                INSTRUCOES
                                        + "Hoje: "
                                        + LocalDate.now()
                                        + ".\n"
                                        + sessao.estado().contexto())
                        .messages(sessao.historico())
                        .user(mensagem)
                        .toolContext(
                                Map.of("usuarioId", usuarioId, "estadoConversa", sessao.estado()))
                        .call()
                        .chatResponse();
        if (resposta == null) {
            return SEM_RESPOSTA;
        }

        var metadados = resposta.getMetadata();
        var uso = metadados.getUsage();
        Duration geracao = metadados.get("eval-duration");
        Integer tokensSaida = uso == null ? null : uso.getCompletionTokens();
        Double tokensPorSegundo =
                geracao == null || !geracao.isPositive() || tokensSaida == null
                        ? null
                        : tokensSaida / (geracao.toNanos() / 1_000_000_000.0);

        log.info(
                "Conversa processada: totalMs={}, tokensEntrada={}, tokensSaida={},"
                        + " tokensPorSegundo={}",
                (System.nanoTime() - inicio) / 1_000_000,
                uso == null ? null : uso.getPromptTokens(),
                tokensSaida,
                tokensPorSegundo);

        String texto =
                resposta.getResults().stream()
                        .map(this::textoDaGeracao)
                        .filter(Objects::nonNull)
                        .filter(t -> !t.isBlank())
                        .distinct()
                        .collect(Collectors.joining("\n\n"));
        return texto.isBlank() ? SEM_RESPOSTA : texto;
    }

    private String textoDaGeracao(Generation geracao) {
        if (ToolCallLimitExceededException.FINISH_REASON.equals(
                geracao.getMetadata().getFinishReason())) {
            List<ToolResponse> parciais =
                    geracao.getMetadata()
                            .getOrDefault(
                                    ToolCallLimitExceededException.METADATA_PARTIAL_TOOL_RESPONSES,
                                    List.of());

            String resultados =
                    parciais.stream()
                            .map(ToolResponse::responseData)
                            .collect(Collectors.joining("\n\n"));

            return resultados.isBlank() ? LIMITE_ATINGIDO : resultados + "\n\n" + LIMITE_ATINGIDO;
        }
        if ("length".equals(geracao.getMetadata().getFinishReason())) {
            return geracao.getOutput().getText()
                    + "\n\nA resposta atingiu o limite de tamanho. Peça para continuar.";
        }
        return geracao.getOutput().getText();
    }
}
