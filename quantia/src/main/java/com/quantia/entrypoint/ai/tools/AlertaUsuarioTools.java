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

    @Tool(name = "listarMeusAlertas",
            returnDirect = true,
            resultConverter = RespostaTextoConverter.class,
            description = "Lista os alertas de preço do usuário atual.")
    public String listar(ToolContext context) {
        var alertas = useCase.listar(ContextoFerramenta.usuarioId(context));
        if (alertas.isEmpty()) {
            return "Você ainda não possui alertas.";
        }
        return alertas.stream()
                .map(alerta -> String.format("%d: %s %s R$ %s (%s)",
                                        alerta.getId(),
                                        alerta.getAtivo().getTicket(),
                                        alerta.getCondicao(),
                                        alerta.getPrecoAlvo().toPlainString(),
                                        alerta.getStatus()))
                .collect(Collectors.joining("\n"));
    }

    @Tool(name = "criarAlertaPreco",
            returnDirect = true,
            resultConverter = RespostaTextoConverter.class,
            description = "Cria um alerta quando o usuário solicitar e informar ativo, condição e preço alvo.")
    public String criar(
            @ToolParam(required = false,
                    description = "Ticker informado ou já selecionado na conversa")
                    String ticket,
            @ToolParam(description = "Compare o preço do ativo com o alvo: menos de = MENOR, mais de"
                                            + " = MAIOR, no máximo = MENOR_IGUAL, no mínimo ="
                                            + " MAIOR_IGUAL, exatamente = IGUAL.")
                    TipoCondicaoAlertaEnum condicao,
            @ToolParam(description = "Preço alvo em reais") BigDecimal precoAlvo, ToolContext context) {

        var estado = ContextoFerramenta.estado(context);
        String codigo = ticket == null && estado != null ? estado.ticket() : ticket;
        if (codigo == null || codigo.isBlank()) {
            return "Para qual ativo você quer criar o alerta?";
        }
        return ContextoFerramenta.alterar(
                operacoes,
                "criarAlertaPreco:" + codigo + ":" + condicao + ":" + precoAlvo,
                () -> {
                    var alerta =
                            useCase.criar(ContextoFerramenta.usuarioId(context),
                                    codigo,
                                    condicao,
                                    precoAlvo);
                    var ativo = alerta.getAtivo();
                    String nomeAtivo =
                            ativo == null || ativo.getNome() == null || ativo.getNome().isBlank()
                                    ? codigo
                                    : ativo.getNome();
                    return "Alerta " + alerta.getId() + " criado para " + nomeAtivo + ".";
                });
    }

    @Tool(name = "cancelarMeuAlerta",
            returnDirect = true,
            resultConverter = RespostaTextoConverter.class,
            description = "Cancela um alerta quando solicitado, usando o ID informado.")
    public String cancelar(@ToolParam(description = "ID do alerta") Long alertaId, ToolContext context) {
        return ContextoFerramenta.alterar(operacoes, "cancelarMeuAlerta:" + alertaId,
                () -> {
                    useCase.cancelar(ContextoFerramenta.usuarioId(context), alertaId);
                    return "Alerta cancelado.";
                });
    }
}
