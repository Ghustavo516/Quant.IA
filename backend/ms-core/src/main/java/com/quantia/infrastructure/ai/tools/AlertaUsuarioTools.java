package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

/**
 * Classe responsavel por orquestrar a solicitação no contexto de Alertas durante a conversa no chat e direcionar a ação da aplicação
 * */
@Component
public class AlertaUsuarioTools {

    private final AlertaUsuarioUseCase useCase;

    public AlertaUsuarioTools(AlertaUsuarioUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "listarMeusAlertas",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Lista os alertas de preço do usuário atual.")
    public String listar(ToolContext context) {
        var alertas = useCase.listar(usuarioId(context));
        if (alertas.isEmpty()) {
            return "Você ainda não possui alertas.";
        }
        return alertas.stream().map(alerta -> String.format("%d: %s %s R$ %s (%s)",
                        alerta.getId(), alerta.getAtivo().getTicket(), alerta.getCondicao(),
                        alerta.getPrecoAlvo().toPlainString(), alerta.getStatus()))
                .collect(Collectors.joining("\n"));
    }

    @Tool(name = "criarAlertaPreco",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cria um alerta quando o usuário solicitar e informar ativo, condição e preço alvo.")
    public String criar(@ToolParam(description = "Ticket do ativo") String ticket,
                        @ToolParam(description = "Condição: MAIOR, MAIOR_IGUAL, MENOR, MENOR_IGUAL ou IGUAL")
                        TipoCondicaoAlertaEnum condicao,
                        @ToolParam(description = "Preço alvo em reais") BigDecimal precoAlvo,
                        ToolContext context) {
        try {
            var alerta = useCase.criar(usuarioId(context), ticket, condicao, precoAlvo);
            return "Alerta criado com ID " + alerta.getId() + ".";
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "cancelarMeuAlerta",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cancela um alerta do usuário quando ele informar o ID e solicitar o cancelamento.")
    public String cancelar(@ToolParam(description = "ID do alerta") Long alertaId, ToolContext context) {
        try {
            useCase.cancelar(usuarioId(context), alertaId);
            return "Alerta cancelado.";
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    private Long usuarioId(ToolContext context) {
        if (context == null || context.getContext() == null || !(context.getContext().get("usuarioId") instanceof Number id) || id.longValue() <= 0) {
            throw new IllegalStateException("Usuário não identificado");
        }
        return id.longValue();
    }
}
