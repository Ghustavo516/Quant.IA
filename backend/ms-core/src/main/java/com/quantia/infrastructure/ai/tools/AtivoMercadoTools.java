package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
import com.quantia.infrastructure.tasks.OperacoesIdempotentes;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;
import java.util.regex.Pattern;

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
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cadastra um ativo solicitado pelo usuário, informando ticket, nome e tipo.")
    public String cadastrar(@ToolParam(description = "Ticket do ativo") String ticket,
                            @ToolParam(description = "Nome do ativo") String nome,
                            @ToolParam(description = "Tipo: ACAO, FII, ETF ou CRIPTO") TipoVariavelEnum tipo, ToolContext contexto) {

        String mensagem = contexto != null && contexto.getContext().get("mensagemUsuario") instanceof String texto ? texto : "";
        if (ticket == null || !Pattern.compile("(?i)(?<![a-z0-9])" + Pattern.quote(ticket) + "(?![a-z0-9])").matcher(mensagem).find()) {
            return "Qual ticker você quer adicionar? Se quiser registrar uma compra, informe também a carteira, a " +
                    "quantidade e o preço por unidade.";
        }
        try {
            AtivoVariavelDomain ativo = new AtivoVariavelDomain();
            ativo.setTicket(ticket);
            ativo.setNome(nome);
            ativo.setTipo(tipo);
            Supplier<String> acao = () -> {
                var salvo = useCase.cadastrar(ativo);
                return "Ativo cadastrado: " + salvo.getTicket() + " - " + salvo.getNome();
            };
            String chave = "cadastrarAtivoMercado:" + ticket.length() + ":" + ticket + ":" + String.valueOf(nome).length() + ":" + nome + ":" + tipo;
            String resposta = operacoes == null ? acao.get() : operacoes.executar(chave, acao);
            return ResultadoFerramenta.sucesso(contexto, "cadastrarAtivoMercado", resposta);
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return ResultadoFerramenta.erro(contexto, "cadastrarAtivoMercado", exception.getMessage());
        }
    }
}
