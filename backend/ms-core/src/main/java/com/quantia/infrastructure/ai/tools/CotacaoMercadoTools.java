package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CotacaoMercadoTools {

    private final CotacaoMercadoUseCase useCase;

    public CotacaoMercadoTools(CotacaoMercadoUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(
            name = "consultarCotacao",
            description = "Consulta o último preço registrado e a data da cotação de um ativo."
    )
    public String consultar(@ToolParam(description = "Ticket do ativo") String ticket) {
        try {
            var cotacao = useCase.consultarUltima(ticket);
            return String.format("%s: R$ %s; data: %s; fonte: %s", cotacao.getAtivo().getTicket(),
                    cotacao.getPreco().toPlainString(), cotacao.getData(), cotacao.getFonte());
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getReason();
        }
    }
}
