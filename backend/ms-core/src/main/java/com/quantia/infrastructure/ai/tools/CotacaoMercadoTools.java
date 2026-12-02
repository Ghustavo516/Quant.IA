package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CotacaoMercadoTools {

    private final CotacaoUseCase useCase;

    public CotacaoMercadoTools(CotacaoUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "consultarCotacao", description = "Consulta a cotação disponível na Brapi e seu horário de mercado; ela pode estar atrasada.")
    public String consultar(@ToolParam(description = "Ticket do ativo") String ticket) {
        try {
            var cotacao = useCase.consultaCotacao(ticket);
            return String.format("%s: R$ %s; data: %s; fonte: %s", cotacao.getAtivo(),
                    cotacao.getPreco().toPlainString(), cotacao.getData(), cotacao.getFonte());
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }
}
