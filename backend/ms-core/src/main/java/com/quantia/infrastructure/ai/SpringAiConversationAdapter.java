package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.infrastructure.ai.tools.CarteiraUsuarioTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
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

    private final CarteiraUsuarioTools carteiras;
    private final ConsultasDiretas consultasDiretas;
    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final FerramentasDoChat ferramentas;

    public SpringAiConversationAdapter(ChatClient chatClient, ChatMemory chatMemory, FerramentasDoChat ferramentas,
                                       CarteiraUsuarioTools carteiras, ConsultasDiretas consultasDiretas) {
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
        String conversationId = "telegram:" + chatId + ":usuario:" + usuarioId;
        var historico = chatMemory.get(conversationId);
        boolean aguardandoNome = !historico.isEmpty() && historico.getLast() instanceof AssistantMessage ultima
                && CarteiraUsuarioTools.PEDIR_NOME.equals(ultima.getText());
        var criacao = carteiras.responderCriacao(usuarioId, message, aguardandoNome);
        if (criacao.isPresent()) {
            consultasDiretas.encerrarCotacao(conversationId);
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(criacao.get())));
            return criacao.get();
        }
        var consulta = consultasDiretas.executar(usuarioId, message, conversationId);
        if (consulta.isPresent()) {
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(consulta.get())));
            return consulta.get();
        }
        var alteracao = carteiras.executarAlteracao(usuarioId, message);
        if (alteracao.isPresent()) {
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(alteracao.get())));
            return alteracao.get();
        }
        var lancamento = carteiras.executarLancamento(usuarioId, message);
        if (lancamento.isPresent()) {
            chatMemory.add(conversationId, List.of(new UserMessage(message), new AssistantMessage(lancamento.get())));
            return lancamento.get();
        }
        RegistroFerramentas registro = new RegistroFerramentas();
        String resposta = consultarModelo(usuarioId, conversationId, message, registro);
        if (CarteiraUsuarioTools.PEDIR_NOME.equals(resposta)) {
            chatMemory.add(conversationId, new AssistantMessage(resposta));
            return resposta;
        }
        if (solicitaAlteracao(message) && !registro.algumaExecutada(FERRAMENTAS_DE_ALTERACAO)) {
            // O modelo pode ter inventado uma confirmação; não conserve essa resposta no histórico.
            String pergunta = ultimaPergunta(resposta);
            String respostaSegura = "Não consegui confirmar essa alteração. "
                    + (pergunta.isEmpty() ? "Verifique os dados e tente novamente; use /ajuda para ver exemplos." : pergunta);
            substituirHistorico(conversationId, message, respostaSegura);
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
            substituirHistorico(conversationId, message, respostaSegura);
            return respostaSegura;
        }
        if (solicitaCotacaoAtual(message) && !registro.algumaExecutada(FERRAMENTAS_DE_COTACAO)) {
            String respostaSegura = "Não consegui consultar a cotação agora. Informe o nome da empresa ou o ticker e tente novamente.";
            substituirHistorico(conversationId, message, respostaSegura);
            return respostaSegura;
        }
        return resposta;
    }

    private String consultarModelo(Long usuarioId, String conversationId, String message, RegistroFerramentas registro) {
        var historico = chatMemory.get(conversationId);
        boolean aguardandoNome = !historico.isEmpty()
                && historico.getLast() instanceof AssistantMessage ultima
                && CarteiraUsuarioTools.PEDIR_NOME.equals(ultima.getText());

        var response = chatClient.prompt().user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .toolCallbacks(ferramentas.selecionar(message))
                .toolContext(Map.of("usuarioId", usuarioId, "conversationId", conversationId,
                        "registroFerramentas", registro, "mensagemUsuario", message, "aguardandoNomeCarteira", aguardandoNome))
                .call().chatResponse();
        if (response == null) {
            return "Não foi possível obter uma resposta agora. Tente novamente.";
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

    private void substituirHistorico(String conversationId, String mensagem, String resposta) {
        chatMemory.clear(conversationId);
        chatMemory.add(conversationId, List.of(new UserMessage(mensagem), new AssistantMessage(resposta)));
    }

}
