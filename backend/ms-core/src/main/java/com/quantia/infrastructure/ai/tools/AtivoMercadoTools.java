package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.enums.TipoVariavelEnum;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class AtivoMercadoTools {

    private final AtivoMercadoUseCase useCase;

    public AtivoMercadoTools(AtivoMercadoUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "consultarAtivoMercado", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Consulta um ativo cadastrado pelo seu ticket.")
    public String consultar(@ToolParam(description = "Ticket do ativo, por exemplo PETR4") String ticket) {
        try {
            AtivoVariavelDomain ativo = useCase.buscar(ticket);
            return String.format("%s - %s (%s)", ativo.getTicket(), ativo.getNome(), ativo.getTipo());
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "cadastrarAtivoMercado", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Cadastra um ativo solicitado pelo usuário, informando ticket, nome e tipo.")
    public String cadastrar(@ToolParam(description = "Ticket do ativo") String ticket,
                            @ToolParam(description = "Nome do ativo") String nome,
                            @ToolParam(description = "Tipo: ACAO, FII, ETF ou CRIPTO") TipoVariavelEnum tipo) {
        try {
            AtivoVariavelDomain ativo = new AtivoVariavelDomain();
            ativo.setTicket(ticket);
            ativo.setNome(nome);
            ativo.setTipo(tipo);
            var salvo = useCase.cadastrar(ativo);
            return "Ativo cadastrado: " + salvo.getTicket() + " - " + salvo.getNome();
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }
}
