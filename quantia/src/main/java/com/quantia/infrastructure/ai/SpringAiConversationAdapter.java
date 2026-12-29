package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.model.tool.ToolCallLimitExceededException;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private static final Logger log = LoggerFactory.getLogger(SpringAiConversationAdapter.class);
    private static final String SEM_RESPOSTA = "Não foi possível obter uma resposta agora. Tente novamente.";
    private static final String LIMITE_ATINGIDO = "Parei esta tarefa porque ela exigiu chamadas demais. Confira o que já foi concluído.";
    private static final Pattern DADO_SEM_FONTE = Pattern.compile(
        "(?iu)(?:R\\$|US\\$|USD|BRL)\\s*\\d|\\b[A-Z][A-Z0-9]{3}[0-9]{1,2}\\b"
        + "|\\b(?:registrei|cadastrei|criei|excluí|cancelei|renomeei|negociad[oa]s?|listad[oa]s?|ticker)\\b"
        + "|\\b(?:carteira|alerta|ativo|compra|venda|operação)\\b.{0,30}\\b(?:criad[oa]|cadastrad[oa]|registrad[oa]|cancelad[oa]|excluíd[oa])\\b");
    private static final Pattern DADO_NUMERICO = Pattern.compile("(?iu)(?:R\\$|US\\$|USD|BRL)\\s*\\d|\\b[A-Z][A-Z0-9]{3}[0-9]{1,2}\\b|\\d+(?:[,.]\\d+)?\\s*%");
    private static final String INSTRUCOES = """
            Você é o assistente financeiro do Quant.IA. Responda em português brasileiro, em até três frases, \
            salvo pedido de detalhes. Não prometa retornos.
            Para perguntas conceituais ou exemplos hipotéticos, explique diretamente. \
            Em explicações conceituais não acrescente tickers ou cotações reais desnecessários. \
            Para consultar ou alterar dados reais, chame a ferramenta correspondente. Nunca simule a execução em texto. Só altere dados \
            por pedido explícito. Uma operação anterior no histórico não atende um novo pedido.
            Preserve nomes, IDs, tickers, quantidades, preços e datas. Nunca invente valores ou tickers. \
            Não afirme que um ativo é inválido sem consulta. Empresas podem ter ações no exterior e BDRs no Brasil. \
            Use pesquisarAtivosMercado para empresas, não consultarAtivoMercado (catálogo interno). Em \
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
            ativo já selecionado no contexto, chame consultarCotacao omitindo nomeOuTicker. Execute a consulta \
            solicitada imediatamente; não peça confirmação para leitura. Para fechamento, use consultarFechamento \
            com data=hoje quando pedirem hoje. Nunca use preço lembrado do histórico como preço atual. \
            Entre X e Y em alertas significa ENTRE, precoAlvo=X, precoMaximo=Y, limites inclusivos. \
            Alertas do exterior exigem moeda explícita; nunca confunda USD com BRL. \
            IPCA é calculado pelo IBGE. Tesouro IPCA+ combina a variação do índice com uma taxa contratada. \
            Venda antecipada pode gerar perdas.
            """;

    private final ChatClient chatClient;
    private final SessoesConversa sessoes;
    private final ConsultasMercadoConversa consultas;
    private final CarteirasConversa carteirasConversa;
    private final AlertasConversa alertasConversa;
    private final RecuperacaoFerramentas recuperacao;

    public SpringAiConversationAdapter(ChatClient chatClient, SessoesConversa sessoes) {
        this(chatClient, sessoes, null);
    }

    public SpringAiConversationAdapter(ChatClient chatClient, SessoesConversa sessoes, ConsultasMercadoConversa consultas) {
        this(chatClient, sessoes, consultas, null, null, null);
    }

    @Autowired
    public SpringAiConversationAdapter(ChatClient chatClient, SessoesConversa sessoes, ConsultasMercadoConversa consultas,
            CarteirasConversa carteirasConversa, AlertasConversa alertasConversa, RecuperacaoFerramentas recuperacao) {
        this.chatClient = chatClient;
        this.sessoes = sessoes;
        this.consultas = consultas;
        this.carteirasConversa = carteirasConversa;
        this.alertasConversa = alertasConversa;
        this.recuperacao = recuperacao;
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
            return "Sua mensagem ficou muito longa. Envie em partes menores para eu acompanhar os" + " detalhes.";
        }

        var sessao = sessoes.obter("telegram:" + chatId + ":usuario:" + usuarioId);
        synchronized (sessao) {
            String resposta = responder(usuarioId, mensagem, sessao);
            sessao.registrar(mensagem, resposta);
            return resposta;
        }
    }

    private String responder(Long usuarioId, String mensagem, SessoesConversa.Sessao sessao) {
        var registro = new RegistroFerramentas();
        var contexto = Map.<String, Object>of("usuarioId", usuarioId, "estadoConversa", sessao.estado(),
            "mensagemOriginal", mensagem, "registroFerramentas", registro);
        var contextoFerramenta = new org.springframework.ai.chat.model.ToolContext(contexto);
        if (carteirasConversa != null) {
            var resultado = carteirasConversa.responder(mensagem, sessao.estado(), contextoFerramenta);
            if (resultado.isPresent()) {
                sessao.estado().consultaMercado(null, null);
                return resultado.get();
            }
        }
        if (alertasConversa != null) {
            var resultado = alertasConversa.responder(mensagem, sessao.estado(), contextoFerramenta);
            if (resultado.isPresent()) {
                sessao.estado().consultaMercado(null, null);
                return resultado.get();
            }
        }
        if (consultas != null) {
            var resultado = consultas.responder(mensagem, sessao.estado(), contextoFerramenta);
            if (resultado.isPresent()) {
                return resultado.get();
            }
        }
        long inicio = System.nanoTime();
        var resposta = chatClient.prompt()
                .system(INSTRUCOES + "Hoje: " + LocalDate.now() + ".\n" + sessao.estado().contexto())
                .messages(sessao.historico()).user(mensagem)
                .toolContext(contexto).call().chatResponse();
        if (resposta == null) {
            return SEM_RESPOSTA;
        }

        var metadados = resposta.getMetadata();
        var uso = metadados.getUsage();
        Duration geracao = metadados.get("eval-duration");
        Integer tokensSaida = uso == null ? null : uso.getCompletionTokens();
        Double tokensPorSegundo = geracao == null || !geracao.isPositive() || tokensSaida == null ? null
            : tokensSaida / (geracao.toNanos() / 1_000_000_000.0);

        log.info("Conversa processada: totalMs={}, tokensEntrada={}, tokensSaida={}," + " tokensPorSegundo={}",
            (System.nanoTime() - inicio) / 1_000_000, uso == null ? null : uso.getPromptTokens(), tokensSaida,
            tokensPorSegundo);

        String texto = resposta.getResults().stream().map(this::textoDaGeracao).filter(Objects::nonNull)
                .filter(t -> !t.isBlank()).distinct().collect(Collectors.joining("\n\n"));
        if (recuperacao != null && !registro.executou() && !texto.isBlank()) {
            var resultado = recuperacao.recuperar(texto, contextoFerramenta);
            if (resultado.isPresent()) {
                return resultado.get();
            }
        }
        boolean conceitoSemDadoReal = mensagem.toLowerCase(java.util.Locale.ROOT)
                .matches(".*(?:o que [ée]|o que s[ãa]o|como funciona|explique o conceito).*")
                && !DADO_NUMERICO.matcher(texto).find();
        boolean envelopeSemExecucao = texto.strip().startsWith("{") || texto.contains("<tool_call>");
        if (consultas != null && !registro.executou() && (envelopeSemExecucao
                || DADO_SEM_FONTE.matcher(texto).find() && !conceitoSemDadoReal)
                && !ConsultasMercadoConversa.hipotetico(mensagem)) {
            log.warn("Resposta com dado ou execução sem ferramenta foi bloqueada.");
            return "Não confirmei esses dados nem executei uma operação. Informe o nome da empresa, ticker ou"
                    + " operação desejada para eu consultar a ferramenta correspondente.";
        }
        return texto.isBlank() ? SEM_RESPOSTA : texto;
    }

    private String textoDaGeracao(Generation geracao) {
        if (ToolCallLimitExceededException.FINISH_REASON.equals(geracao.getMetadata().getFinishReason())) {
            List<ToolResponse> parciais = geracao.getMetadata()
                    .getOrDefault(ToolCallLimitExceededException.METADATA_PARTIAL_TOOL_RESPONSES, List.of());

            String resultados = parciais.stream().map(ToolResponse::responseData).collect(Collectors.joining("\n\n"));

            return resultados.isBlank() ? LIMITE_ATINGIDO : resultados + "\n\n" + LIMITE_ATINGIDO;
        }
        if ("length".equals(geracao.getMetadata().getFinishReason())) {
            return geracao.getOutput().getText() + "\n\nA resposta atingiu o limite de tamanho. Peça para continuar.";
        }
        return geracao.getOutput().getText();
    }
}
