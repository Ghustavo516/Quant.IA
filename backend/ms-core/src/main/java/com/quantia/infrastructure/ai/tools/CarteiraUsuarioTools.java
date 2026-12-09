package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CarteiraDomain;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
public class CarteiraUsuarioTools {

    private final CarteiraUsuarioUseCase useCase;

    public CarteiraUsuarioTools(CarteiraUsuarioUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "listarMinhasCarteiras", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Lista as carteiras do usuário atual.")
    public String listar(ToolContext context) {
        var carteiras = useCase.listar(usuarioId(context));
        if (carteiras.isEmpty()) {
            return "Você ainda não possui carteiras.";
        }
        return "Suas carteiras:\n" + carteiras.stream().map(carteira -> carteira.getId() + ": " + carteira.getNome())
                .collect(Collectors.joining("\n"));
    }

    @Tool(name = "consultarMinhaCarteira", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Consulta as posições de uma carteira pelo ID.")
    public String consultar(@ToolParam(description = "ID da carteira") Long carteiraId, ToolContext context) {
        try {
            CarteiraDomain carteira = useCase.buscar(usuarioId(context), carteiraId);
            if (carteira.getAtivoPosicaoVariavelList() == null || carteira.getAtivoPosicaoVariavelList().isEmpty()) {
                return "A carteira " + carteira.getNome() + " ainda não tem posições.";
            }
            String posicoes = carteira.getAtivoPosicaoVariavelList().stream().map(posicao -> {
                int quantidade = posicao.getAtivoLancamentoList().stream()
                        .mapToInt(lancamento -> lancamento.getTipoOperacao() == TipoOperacaoEnum.ENTRADA
                                ? lancamento.getQuantidade() : -lancamento.getQuantidade()).sum();
                return posicao.getAtivoVariavel().getTicket() + ": " + quantidade + " unidade(s)";
            }).collect(Collectors.joining("\n"));
            return "Carteira " + carteira.getNome() + ":\n" + posicoes;
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return "Carteira não encontrada.";
        }
    }

    @Tool(name = "criarCarteira", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Cria uma carteira somente quando o usuário solicitar e informar o nome.")
    public String criar(@ToolParam(description = "Nome da carteira") String nome, ToolContext context) {
        try {
            CarteiraDomain carteira = useCase.criar(usuarioId(context), nome);
            return "Carteira " + carteira.getNome() + " criada com ID " + carteira.getId() + ".";
        } catch (BadRequestException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "renomearMinhaCarteira", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Altera o nome de uma carteira do usuário quando ele informar o ID e o novo nome.")
    public String renomear(@ToolParam(description = "ID da carteira") Long carteiraId,
                            @ToolParam(description = "Novo nome") String nome, ToolContext context) {
        try {
            CarteiraDomain carteira = useCase.renomear(usuarioId(context), carteiraId, nome);
            return "Carteira renomeada para " + carteira.getNome() + ".";
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "excluirMinhaCarteira", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Exclui a carteira e seus lançamentos somente quando o usuário solicitar expressamente e informar o ID.")
    public String excluir(@ToolParam(description = "ID da carteira") Long carteiraId, ToolContext context) {
        try {
            useCase.excluir(usuarioId(context), carteiraId);
            return "Carteira e lançamentos excluídos.";
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "registrarLancamentoCarteira", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = """
        Registra uma compra ou venda na carteira com a data de hoje. 
        Só use quando o usuário informar carteira, ativo, tipo, quantidade e preço.
        """
    )
    public String registrar(@ToolParam(description = "ID da carteira") Long carteiraId,
                            @ToolParam(description = "Ticket do ativo") String ticket,
                            @ToolParam(description = "ENTRADA para compra ou SAIDA para venda") TipoOperacaoEnum tipo,
                            @ToolParam(description = "Quantidade de unidades") Integer quantidade,
                            @ToolParam(description = "Preço por unidade em reais") BigDecimal precoUnitario,
                            ToolContext context) {
        try {
            useCase.registrarLancamento(usuarioId(context), carteiraId, ticket, tipo, quantidade, precoUnitario, null);
            return "Lançamento registrado na carteira.";
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    private Long usuarioId(ToolContext context) {
        if (context == null || context.getContext() == null
                || !(context.getContext().get("usuarioId") instanceof Number id) || id.longValue() <= 0) {
            throw new IllegalStateException("Usuário não identificado");
        }
        return id.longValue();
    }
}
