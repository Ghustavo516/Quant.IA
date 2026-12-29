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

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class AtivoMercadoTools {

    private final AtivoMercadoUseCase useCase;

    private final OperacoesIdempotentesPort operacoes;

    public AtivoMercadoTools(AtivoMercadoUseCase useCase, OperacoesIdempotentesPort operacoes) {
        this.useCase = useCase;
        this.operacoes = operacoes;
    }

    @Tool(name = "consultarAtivoMercado", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Consulta APENAS um ativo do catálogo interno pelo ticker explicitamente informado."
            + " Para pesquisar empresas, descobrir códigos ou cotações use pesquisarAtivosMercado/consultarCotacao.")
    public String consultar(@ToolParam(description = "Ticket do ativo, por exemplo PETR4") String ticket) {
        try {
            AtivoVariavelDomain ativo = useCase.buscar(ticket);
            return String.format("%s - %s (%s)", ativo.getTicket(), ativo.getNome(), ativo.getTipo());
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return "Não encontrei esse ativo no catálogo interno. Isso não significa que ele não exista no mercado."
                    + " Para consultar empresas ou preços, use a pesquisa de mercado.";
        }
    }

    @Tool(name = "cadastrarAtivoMercado", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cadastra um ativo no catálogo de mercado, somente quando solicitado"
            + " explicitamente com ticker, nome e tipo informados. Para ativos em"
            + " carteira, use registrarLancamentoCarteira.")
    public String cadastrar(@ToolParam(description = "Ticket do ativo") String ticket,
            @ToolParam(description = "Nome do ativo") String nome,
            @ToolParam(description = "Tipo: ACAO, FII, ETF ou CRIPTO") TipoVariavelEnum tipo, ToolContext contexto) {

        if (contexto != null && contexto.getContext().get("mensagemOriginal") instanceof String mensagem) {
            String original = normalizar(mensagem);
            if (!original.matches("(?s).*\\b(?:cadastre|cadastra|cadastrar|cadastrem)\\b.*")
                    || original.matches("(?s).*\\b(?:nao|nunca|jamais|sem|como|explique|exemplo|hipotetic\\w*)"
                            + "\\b.{0,100}\\bcadastr\\w*\\b.*")) {
                return "Nenhum ativo foi cadastrado. Para cadastrar, envie um pedido explícito com ticker, nome e tipo.";
            }
            if (!contemLiteral(original, ticket) || !contemLiteral(original, nome)
                    || tipo == null || !tipoInformado(original, tipo)) {
                return "Para cadastrar sem inventar dados, informe explicitamente o ticker, o nome e o tipo "
                        + "(ACAO, FII, ETF ou CRIPTO) no pedido.";
            }
        }

        String chave = "cadastrarAtivoMercado:" + String.valueOf(ticket).length() + ":" + ticket + ":"
                + String.valueOf(nome).length() + ":" + nome + ":" + tipo;
        return ContextoFerramenta.alterar(operacoes, chave, () -> {
            AtivoVariavelDomain ativo = new AtivoVariavelDomain();
            ativo.setTicket(ticket);
            ativo.setNome(nome);
            ativo.setTipo(tipo);
            var salvo = useCase.cadastrar(ativo);
            return "Ativo cadastrado: " + salvo.getTicket() + " - " + salvo.getNome();
        });
    }

    private static boolean tipoInformado(String mensagem, TipoVariavelEnum tipo) {
        String alternativas = switch (tipo) {
            case ACAO -> "acao|acoes";
            case FII -> "fii|fundos? imobiliarios?";
            case ETF -> "etf|etfs";
            case CRIPTO -> "cripto|criptomoedas?|criptoativos?";
        };
        return Pattern.compile("\\b(?:" + alternativas + ")\\b").matcher(mensagem).find();
    }

    private static boolean contemLiteral(String mensagem, String valor) {
        return valor != null && !valor.isBlank()
                && Pattern.compile("(?<![\\p{L}\\p{N}_.-])" + Pattern.quote(normalizar(valor))
                        + "(?![\\p{L}\\p{N}_-]|\\.[\\p{L}\\p{N}])").matcher(mensagem).find();
    }

    private static String normalizar(String valor) {
        return Normalizer.normalize(valor.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("\\s+", " ");
    }
}
