package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class AtivoMercadoTools {

    private final AtivoMercadoUseCase useCase;

    private final OperacoesIdempotentesPort operacoes;

    public AtivoMercadoTools(AtivoMercadoUseCase useCase, OperacoesIdempotentesPort operacoes) {
        this.useCase = useCase;
        this.operacoes = operacoes;
    }

    @Tool(name = "consultarAtivoMercado",
          returnDirect = true,
          resultConverter = RespostaTextoConverter.class,
          description = "Consulta um ativo cadastrado pelo seu ticket.")
    public String consultar(
            @ToolParam(description = "Ticket do ativo, por exemplo PETR4") String ticket) {
        try {
            AtivoVariavelDomain ativo = useCase.buscar(ticket);
            return String.format(
                    "%s - %s (%s)", ativo.getTicket(), ativo.getNome(), ativo.getTipo());
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "cadastrarAtivoMercado",
          returnDirect = true,
          resultConverter = RespostaTextoConverter.class,
          description =
                    "Cadastra um ativo no catálogo de mercado, somente quando solicitado"
                            + " explicitamente com ticker, nome e tipo informados. Para ativos em"
                            + " carteira, use registrarLancamentoCarteira.")
    public String cadastrar(
            @ToolParam(description = "Ticket do ativo") String ticket,
            @ToolParam(description = "Nome do ativo") String nome,
            @ToolParam(description = "Tipo: ACAO, FII, ETF ou CRIPTO") TipoVariavelEnum tipo,
            ToolContext contexto) {

        String chave = "cadastrarAtivoMercado:"
                        + String.valueOf(ticket).length() + ":"
                        + ticket + ":"
                        + String.valueOf(nome).length() + ":"
                        + nome + ":" + tipo;
        return ContextoFerramenta.alterar(
                operacoes,
                chave,
                () -> {
                    AtivoVariavelDomain ativo = new AtivoVariavelDomain();
                    ativo.setTicket(ticket);
                    ativo.setNome(nome);
                    ativo.setTipo(tipo);
                    var salvo = useCase.cadastrar(ativo);
                    return "Ativo cadastrado: " + salvo.getTicket() + " - " + salvo.getNome();
                });
    }
}
