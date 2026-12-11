package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.infrastructure.ai.tools.CarteiraUsuarioTools;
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
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private static final Set<String> FERRAMENTAS_DE_ALTERACAO = Set.of(
            "criarCarteira", "renomearMinhaCarteira", "excluirMinhaCarteira", "registrarLancamentoCarteira",
            "criarAlertaPreco", "cancelarMeuAlerta", "cadastrarAtivoMercado");

    private static final Pattern PEDIDO_DE_ALTERACAO = Pattern.compile(
            "\\b(crie|criar|cadastre|cadastrar|registre|registrar|lance|lancar|adicione|adicionar|inclua|" +
                    "incluir|renomeie|renomear|altere|alterar|mude|mudar|exclua|excluir|apague|apagar|remova|" +
                    "remover|cancele|cancelar|compre|comprar|vender)\\b|\\bvenda\\s+\\d+\\b");

    private static final Set<String> FERRAMENTAS_DE_CARTEIRA = Set.of("listarMinhasCarteiras", "consultarMinhaCarteira");

    private static final Set<String> FERRAMENTAS_DE_ALERTA = Set.of("listarMeusAlertas");

    private static final Set<String> FERRAMENTAS_DE_COTACAO = Set.of("consultarCotacao");

    private static final Logger log = LoggerFactory.getLogger(SpringAiConversationAdapter.class);

    private final SessoesConversa sessoes;

    private final CarteiraUsuarioTools carteiras;

    private final ConsultasDiretas consultasDiretas;

    private final ChatClient chatClient;

    private final ChatMemory chatMemory;

    private final FerramentasDoChat ferramentas;

    public SpringAiConversationAdapter(ChatClient chatClient, ChatMemory chatMemory, FerramentasDoChat ferramentas,
                                       CarteiraUsuarioTools carteiras, ConsultasDiretas consultasDiretas) {
        this(chatClient, chatMemory, ferramentas, carteiras, consultasDiretas, new SessoesConversa(200, 30));
    }

    @Autowired
    public SpringAiConversationAdapter(ChatClient chatClient, ChatMemory chatMemory, FerramentasDoChat ferramentas,
                                       CarteiraUsuarioTools carteiras, ConsultasDiretas consultasDiretas,
                                       SessoesConversa sessoes) {
        this.sessoes = sessoes;
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
        this.ferramentas = ferramentas;
        this.carteiras = carteiras;
        this.consultasDiretas = consultasDiretas;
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
        boolean aguardandoNome = estado.pendente() == EstadoConversa.Pendente.NOME_CARTEIRA;
        String normalizada = Normalizer.normalize(message == null ? "" : message, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip().replaceAll("[.!?]+$", "");
        if (normalizada.matches("(?:cancelar|cancele|cancela|desisti|nao|deixa pra la|mudei de ideia|esquece|esqueca)")
                && estado.pendente() != EstadoConversa.Pendente.NENHUMA) {
            estado.concluir();
            String resposta = "Tudo bem, cancelei a tarefa pendente. Como posso ajudar agora?";
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(resposta)));
            return resposta;
        }
        if (aguardandoNome && carteiras.interrompeCriacao(message)) {
            estado.concluir();
            aguardandoNome = false;
        }
        var criacao = carteiras.responderCriacao(usuarioId, message, aguardandoNome, estado);
        if (criacao.isPresent()) {
            if (CarteiraUsuarioTools.PEDIR_NOME.equals(criacao.get())) {
                estado.aguardarNome();
            } else {
                estado.concluir();
            }
            consultasDiretas.encerrarCotacao(conversationId);
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(criacao.get())));
            return criacao.get();
        }
        var consulta = consultasDiretas.executar(usuarioId, message, conversationId, estado);
        if (consulta.isPresent()) {
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(consulta.get())));
            return consulta.get();
        }
        var alteracao = carteiras.executarAlteracao(usuarioId, message);
        if (alteracao.isPresent()) {
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(alteracao.get())));
            return alteracao.get();
        }
        var lancamento = carteiras.executarLancamento(usuarioId, message, estado);
        if (lancamento.isPresent()) {
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(lancamento.get())));
            return lancamento.get();
        }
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
        if (CarteiraUsuarioTools.PEDIR_NOME.equals(resposta)) {
            estado.aguardarNome();
            chatMemory.add(conversationId, new AssistantMessage(resposta));
            return resposta;
        }
        if (solicitaAlteracao(message) && !registro.algumaExecutada(FERRAMENTAS_DE_ALTERACAO)) {
            // O modelo pode ter inventado uma confirmação; não conserve essa resposta no histórico.
            String pergunta = ultimaPergunta(resposta);
            String respostaSegura = "Não consegui confirmar essa alteração. "
                    + (pergunta.isEmpty() ? "Verifique os dados e tente novamente; use /ajuda para ver exemplos." : pergunta);
            substituirHistorico(conversationId, message, respostaSegura, historico);
            return respostaSegura;
        }
        boolean faltamCarteiras = solicitaDadosPessoais(message, "carteiras?")
                && !registro.algumaExecutada(FERRAMENTAS_DE_CARTEIRA);
        boolean faltamAlertas = solicitaDadosPessoais(message, "alertas?")
                && !registro.algumaExecutada(FERRAMENTAS_DE_ALERTA);
        if ((faltamCarteiras || faltamAlertas) && !registro.algumaExecutada(FERRAMENTAS_DE_ALTERACAO)) {
            String faltante = faltamCarteiras && faltamAlertas ? "suas carteiras e seus alertas"
                    : faltamCarteiras ? "suas carteiras" : "seus alertas";
            String respostaSegura = "Não consegui consultar " + faltante + " agora. Tente novamente.";
            if ((faltamCarteiras && registro.algumaExecutada(FERRAMENTAS_DE_ALERTA))
                    || (faltamAlertas && registro.algumaExecutada(FERRAMENTAS_DE_CARTEIRA))) {
                respostaSegura = resposta + "\n\n" + respostaSegura;
            }
            substituirHistorico(conversationId, message, respostaSegura, historico);
            return respostaSegura;
        }
        if (solicitaCotacaoAtual(message) && !registro.algumaExecutada(FERRAMENTAS_DE_COTACAO)) {
            String respostaSegura = "Não consegui consultar a cotação agora. Informe o nome da empresa ou o ticker e tente novamente.";
            substituirHistorico(conversationId, message, respostaSegura, historico);
            return respostaSegura;
        }
        return resposta;
    }

    private String consultarModelo(Long usuarioId, String conversationId, String message, RegistroFerramentas registro,
                                   EstadoConversa estado) {
        boolean aguardandoNome = estado.pendente() == EstadoConversa.Pendente.NOME_CARTEIRA;
        var response = chatClient.prompt()
                .system(AiConfiguration.INSTRUCOES + "\nHoje é " + LocalDate.now() + ".\n" + estado.contexto())
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .toolCallbacks(ferramentas.selecionar(message, estado).toArray(ToolCallback[]::new))
                .toolContext(Map.of("usuarioId", usuarioId, "conversationId", conversationId,
                        "registroFerramentas", registro, "mensagemUsuario", message,
                        "aguardandoNomeCarteira", aguardandoNome, "estadoConversa", estado))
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

    private boolean solicitaAlteracao(String message) {
        if (message == null || message.isBlank()) {
            return false;
        }
        String normalizada = Normalizer.normalize(message, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip();
        if (normalizada.matches("^(como|o que|por que|qual|quais|quando|onde|posso|e possivel)\\b.*")
                || normalizada.matches(".*\\b(nao|nunca)\\s+(crie|cadastre|registre|lance|adicione|inclua|" +
                "renomeie|altere|mude|exclua|apague|remova|cancele|compre|venda)\\b.*")) {
            return false;
        }
        return PEDIDO_DE_ALTERACAO.matcher(normalizada).find();
    }

    private boolean solicitaDadosPessoais(String message, String assunto) {
        if (message == null) {
            return false;
        }
        String texto = Normalizer.normalize(message, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
        return texto.matches(".*\\b(minha|minhas|meu|meus)\\s+" + assunto + "\\b.*");
    }

    private boolean solicitaCotacaoAtual(String message) {
        if (message == null) {
            return false;
        }
        String texto = Normalizer.normalize(message, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip();
        if (texto.matches("^(o que (e|sao)|como funciona|explique|defina)\\b.*")) {
            return false;
        }
        return texto.matches(".*\\bcotacao\\b.*")
                || (texto.matches(".*\\b(preco|valor|quanto custa|quanto vale)\\b.*")
                && texto.matches(".*\\b(acao|acoes|ativo|empresa|hoje|agora|atual|[a-z]{4}[0-9]{1,2}f?)\\b.*"));
    }

    private String ultimaPergunta(String resposta) {
        int fim = resposta.lastIndexOf('?');
        if (fim < 0) {
            return "";
        }
        int inicio = Math.max(resposta.lastIndexOf('\n', fim), Math.max(resposta.lastIndexOf('.', fim),
                Math.max(resposta.lastIndexOf('!', fim), resposta.lastIndexOf('?', fim - 1))));
        String pergunta = resposta.substring(inicio + 1, fim + 1).strip();
        return pergunta.length() <= 250 ? pergunta : "";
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
