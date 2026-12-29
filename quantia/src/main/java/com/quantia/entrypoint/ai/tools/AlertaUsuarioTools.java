package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
public class AlertaUsuarioTools {

    private final AlertaUsuarioUseCase useCase;

    private final OperacoesIdempotentesPort operacoes;

    public AlertaUsuarioTools(AlertaUsuarioUseCase useCase, OperacoesIdempotentesPort operacoes) {
        this.useCase = useCase;
        this.operacoes = operacoes;
    }

    @Tool(name = "listarMeusAlertas", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Lista os alertas de preço do usuário atual.")
    public String listar(ToolContext context) {
        var alertas = useCase.listar(ContextoFerramenta.usuarioId(context));
        if (alertas.isEmpty()) {
            return "Você ainda não possui alertas.";
        }
        return alertas.stream().map(alerta -> {
            String moeda = alerta.getMoeda() == null ? "BRL" : alerta.getMoeda();
            String alvo = alerta.getCondicao() == TipoCondicaoAlertaEnum.ENTRE
                ? "ENTRE " + alerta.getPrecoAlvo().toPlainString() + " e " + alerta.getPrecoMaximo().toPlainString()
                : alerta.getCondicao() + " " + alerta.getPrecoAlvo().toPlainString();
            return alerta.getId() + ": " + alerta.getAtivo().getTicket() + " " + moeda + " " + alvo
                + " (" + alerta.getStatus() + ")";
        }).collect(Collectors.joining("\n"));
    }

    public String criar(String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo, ToolContext context) {
        return criar(ticket, condicao, precoAlvo, null, null, context);
    }

    @Tool(name = "criarAlertaPreco", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cria alerta de preço solicitado. ENTRE representa faixa inclusiva, com preço mínimo em precoAlvo e máximo em precoMaximo. Exige moeda para ativos estrangeiros. Não invente dados ausentes.")
    public String criar(
            @ToolParam(required = false, description = "Ticker informado ou já selecionado na conversa") String ticket,
            @ToolParam(required = false, description = "Compare o preço do ativo com o alvo: menos de = MENOR, mais de"
                    + " = MAIOR, no máximo = MENOR_IGUAL, no mínimo ="
                    + " MAIOR_IGUAL, exatamente = IGUAL, entre dois valores = ENTRE.") TipoCondicaoAlertaEnum condicao,
            @ToolParam(required = false, description = "Preço alvo ou mínimo inclusivo da faixa") BigDecimal precoAlvo,
            @ToolParam(required = false, description = "Máximo inclusivo da faixa; somente para ENTRE") BigDecimal precoMaximo,
            @ToolParam(required = false, description = "Moeda ISO 4217 informada, por exemplo BRL ou USD") String moeda,
            ToolContext context) {

        var estado = ContextoFerramenta.estado(context);
        String codigo = ticket;
        if ((codigo == null || codigo.isBlank()) && estado != null) {
            codigo = estado.ticketMercado() != null ? estado.ticketMercado() : estado.ticket();
        }
        if (codigo == null || codigo.isBlank()) {
            return "Para qual ativo você quer criar o alerta?";
        }
        if (condicao == null || precoAlvo == null) {
            return "Informe a condição e o preço do alerta, ou os limites mínimo e máximo da faixa.";
        }
        if (context != null && context.getContext().get("mensagemOriginal") instanceof String mensagem) {
            String erro = ConferenciaAlerta.validar(mensagem, estado, codigo, condicao, precoAlvo, precoMaximo, moeda);
            if (erro != null) return erro;
        }
        final String tickerAlerta = codigo;
        return ContextoFerramenta.alterar(operacoes, "criarAlertaPreco:" + codigo + ":" + condicao + ":" + precoAlvo
                + ":" + precoMaximo + ":" + moeda,
            () -> {
                var alerta = precoMaximo == null && moeda == null
                    ? useCase.criar(ContextoFerramenta.usuarioId(context), tickerAlerta, condicao, precoAlvo)
                    : useCase.criar(ContextoFerramenta.usuarioId(context), tickerAlerta, condicao, precoAlvo, precoMaximo, moeda);
                var ativo = alerta.getAtivo();
                String nomeAtivo = ativo == null || ativo.getNome() == null || ativo.getNome().isBlank() ? tickerAlerta
                    : ativo.getNome();
                String divisa = alerta.getMoeda() == null ? "BRL" : alerta.getMoeda();
                String alvo = condicao == TipoCondicaoAlertaEnum.ENTRE
                    ? "entre " + precoAlvo.toPlainString() + " e " + precoMaximo.toPlainString() + " (inclusive)"
                    : condicao + " " + precoAlvo.toPlainString();
                return "Alerta " + alerta.getId() + " criado para " + nomeAtivo + " (" + tickerAlerta + "): "
                    + divisa + " " + alvo + ".";
            });
    }

    @Tool(name = "cancelarMeuAlerta", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cancela um alerta quando solicitado, usando o ID informado.")
    public String cancelar(@ToolParam(description = "ID do alerta") Long alertaId, ToolContext context) {
        if (context != null && context.getContext().get("mensagemOriginal") instanceof String original) {
            String mensagem = ConferenciaDadosConversa.normalizar(original);
            var id = java.util.regex.Pattern.compile("\\b(?:id|alerta(?: de)?(?: id)?)\\s*:?\\s*(\\d+)\\b").matcher(mensagem);
            if (alertaId == null || !id.find() || !id.group(1).equals(alertaId.toString())) {
                return "Informe o ID do alerta que você quer cancelar.";
            }
        }
        return ContextoFerramenta.alterar(operacoes, "cancelarMeuAlerta:" + alertaId, () -> {
            useCase.cancelar(ContextoFerramenta.usuarioId(context), alertaId);
            return "Alerta cancelado.";
        });
    }
}
