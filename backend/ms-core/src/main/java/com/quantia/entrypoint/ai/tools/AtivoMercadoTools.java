package com.quantia.entrypoint.ai.tools;

import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class AtivoMercadoTools {

    private final AtivoMercadoUseCase useCase;

    @Autowired(required = false)
    private OperacoesIdempotentes operacoes;

    public AtivoMercadoTools(AtivoMercadoUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "consultarAtivoMercado",
            returnDirect = false, resultConverter = RespostaTextoConverter.class,
            description = "Consulta um ativo cadastrado pelo seu ticket.")
    public String consultar(@ToolParam(description = "Ticket do ativo, por exemplo PETR4") String ticket) {
        try {
            AtivoVariavelDomain ativo = useCase.buscar(ticket);
            return String.format("%s - %s (%s)", ativo.getTicket(), ativo.getNome(), ativo.getTipo());
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "cadastrarAtivoMercado",
            returnDirect = true,
            resultConverter = RespostaTextoConverter.class,
            description = "Cadastra um ativo solicitado pelo usuário, informando ticket, nome e tipo.")
    public String cadastrar(@ToolParam(description = "Ticket do ativo") String ticket,
                            @ToolParam(description = "Nome do ativo") String nome,
                            @ToolParam(description = "Tipo: ACAO, FII, ETF ou CRIPTO") TipoVariavelEnum tipo, ToolContext contexto) {

        String chave = "cadastrarAtivoMercado:" + String.valueOf(ticket).length() + ":" + ticket + ":"
                + String.valueOf(nome).length() + ":" + nome + ":" + tipo;

        return ResultadoFerramenta.alterar(operacoes, chave, "cadastrarAtivoMercado", contexto, () -> {
            AtivoVariavelDomain ativo = new AtivoVariavelDomain();
            ativo.setTicket(ticket);
            ativo.setNome(nome);
            ativo.setTipo(tipo);
            var salvo = useCase.cadastrar(ativo);
            return "Ativo cadastrado: " + salvo.getTicket() + " - " + salvo.getNome();
        });
    }

}
