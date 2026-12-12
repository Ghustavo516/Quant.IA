package com.quantia.entrypoint.ai.tools;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
public class AlertaUsuarioTools {

    private final AlertaUsuarioUseCase useCase;

    @Autowired(required = false)
    private OperacoesIdempotentes operacoes;

    public AlertaUsuarioTools(AlertaUsuarioUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "listarMeusAlertas",
            returnDirect = false,
            resultConverter = RespostaTextoConverter.class,
            description = "Lista os alertas de preço do usuário atual.")
    public String listar(ToolContext context) {
        var alertas = useCase.listar(ResultadoFerramenta.usuarioId(context));
        if (alertas.isEmpty()) {
            return "Você ainda não possui alertas.";
        }
        return alertas.stream().map(alerta -> String.format("%d: %s %s R$ %s (%s)",
                        alerta.getId(), alerta.getAtivo().getTicket(), alerta.getCondicao(),
                        alerta.getPrecoAlvo().toPlainString(), alerta.getStatus()))
                .collect(Collectors.joining("\n"));
    }

    @Tool(name = "criarAlertaPreco",
            returnDirect = true,
            resultConverter = RespostaTextoConverter.class,
            description = "Cria um alerta quando o usuário solicitar e informar ativo, condição e preço alvo.")
    public String criar(@ToolParam(required = false, description = "Ticker informado ou já selecionado na conversa") String ticket,
                        @ToolParam(description = "Condição: MAIOR, MAIOR_IGUAL, MENOR, MENOR_IGUAL ou IGUAL")
                        TipoCondicaoAlertaEnum condicao,
                        @ToolParam(description = "Preço alvo em reais") BigDecimal precoAlvo,
                        ToolContext context) {

        var estado = ResultadoFerramenta.estado(context);
        String codigo = ticket == null && estado != null ? estado.ticket() : ticket;
        if (codigo == null || codigo.isBlank()) {
            return ResultadoFerramenta.faltantes(context, "criarAlertaPreco", "Para qual ativo você quer criar o alerta?");
        }
        return ResultadoFerramenta.alterar(operacoes, "criarAlertaPreco:" + codigo + ":" + condicao + ":" + precoAlvo,
                "criarAlertaPreco", context, () -> {
                    var alerta = useCase.criar(ResultadoFerramenta.usuarioId(context), codigo, condicao, precoAlvo);
                    return "Alerta criado para " + alerta.getAtivo().getNome() + ".";
                });
    }

    @Tool(name = "cancelarMeuAlerta",
            returnDirect = true,
            resultConverter = RespostaTextoConverter.class,
            description = "Cancela um alerta quando a pessoa pedir cancelar, apagar ou remover o alerta e informar " +
                    "o ID. Exemplo: 'cancele meu alerta de ID 8' chama esta ferramenta com alertaId=8. " +
                    "Só confirme após o resultado da ferramenta.")
    public String cancelar(@ToolParam(description = "ID do alerta") Long alertaId, ToolContext context) {
        return ResultadoFerramenta.alterar(operacoes, "cancelarMeuAlerta:" + alertaId, "cancelarMeuAlerta",
                context, () -> {
                    useCase.cancelar(ResultadoFerramenta.usuarioId(context), alertaId);
                    return "Alerta cancelado.";
                });
    }
}
