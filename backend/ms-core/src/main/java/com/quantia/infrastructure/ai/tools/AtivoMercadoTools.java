package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class AtivoMercadoTools {

    private final AtivoMercadoUseCase useCase;

    public AtivoMercadoTools(AtivoMercadoUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "consultarAtivoMercado", description = "Consulta um ativo cadastrado pelo seu ticket.")
    public String consultar(@ToolParam(description = "Ticket do ativo, por exemplo PETR4") String ticket) {
        try {
            AtivoVariavelDomain ativo = useCase.buscar(ticket);
            return String.format("%s - %s (%s)", ativo.getTicket(), ativo.getNome(), ativo.getTipo());
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }
}
