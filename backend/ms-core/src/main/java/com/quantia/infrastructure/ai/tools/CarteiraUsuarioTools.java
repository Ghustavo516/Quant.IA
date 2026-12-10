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
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class CarteiraUsuarioTools {

    public static final String PEDIR_NOME = "Qual nome você quer dar à carteira?";

    private static final Pattern EXCLUIR = Pattern.compile("^exclua (?:a |minha )?carteira (?:de )?id ([1-9][0-9]{0,17})[.!]?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern RENOMEAR = Pattern.compile("^renomeie (?:a |minha )?carteira (?:de )?id ([1-9][0-9]{0,17}) para ([\\p{L}0-9 _-]{1,80})[.!]?$", Pattern.CASE_INSENSITIVE);

    private static final Pattern PEDIDO_LANCAMENTO = Pattern.compile(
            "^registre (?:uma? |a )?(compra|venda) de ([1-9][0-9]*) unidades? de ([a-zA-Z0-9.\\-]{1,32})" +
                    " por R\\$ ([0-9]+(?:[.,][0-9]{1,2})?) cada na carteira de ID ([1-9][0-9]*)[.!]?$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private static final Pattern PEDIDO_CRIACAO = Pattern.compile(
            "(?iu)^(?:eu )?(?:quero |gostaria de |por favor[, ]+|pode )?(?:crie|criar|cadastre|cadastrar) " +
                    "(?:uma |a |minha )?carteira (?:chamada|denominada|intitulada|(?:com (?:o " +
                    ")?)?nome)\\s*:?\\s*(.+)$");

    private final CarteiraUsuarioUseCase useCase;

    public CarteiraUsuarioTools(CarteiraUsuarioUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "listarMinhasCarteiras",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Lista as carteiras do usuário atual.")
    public String listar(ToolContext context) {
        var carteiras = useCase.listarResumo(usuarioId(context));
        if (carteiras.isEmpty()) {
            return "Você ainda não possui carteiras.";
        }
        return "Suas carteiras:\n" + carteiras.stream().map(carteira -> carteira.getId() + ": " + carteira.getNome())
                .collect(Collectors.joining("\n"));
    }

    @Tool(name = "consultarMinhaCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Consulta as posições de uma carteira pelo ID.")
    public String consultar(@ToolParam(description = "ID da carteira") Long carteiraId, ToolContext context) {
        try {
            CarteiraDomain carteira = useCase.buscar(usuarioId(context), carteiraId);
            if (carteira.getAtivoPosicaoVariavelList() == null || carteira.getAtivoPosicaoVariavelList().isEmpty()) {
                return "A carteira " + carteira.getNome() + " ainda não tem posições.";
            }
            String posicoes = carteira.getAtivoPosicaoVariavelList().stream().map(posicao -> {
                long quantidade = posicao.getAtivoLancamentoList().stream()
                        .mapToLong(lancamento -> lancamento.getTipoOperacao() == TipoOperacaoEnum.ENTRADA
                                ? lancamento.getQuantidade().longValue() : -lancamento.getQuantidade().longValue()).sum();
                return posicao.getAtivoVariavel().getTicket() + ": " + quantidade + " unidade(s)";
            }).collect(Collectors.joining("\n"));
            return "Carteira " + carteira.getNome() + ":\n" + posicoes;
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return "Carteira não encontrada.";
        }
    }

    @Tool(name = "criarCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cria uma carteira somente quando o usuário solicitar e informar o nome.")
    public String criar(@ToolParam(description = "Nome da carteira") String nome, ToolContext context) {
        if (!nomeInformado(nome, context)) {
            return PEDIR_NOME;
        }
        try {
            CarteiraDomain carteira = useCase.criar(usuarioId(context), nome);
            return "Carteira " + carteira.getNome() + " criada com ID " + carteira.getId() + ".";
        } catch (BadRequestException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "renomearMinhaCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Altera o nome de uma carteira do usuário quando ele informar o ID e o novo nome.")
    public String renomear(@ToolParam(description = "ID da carteira") Long carteiraId,
                            @ToolParam(description = "Novo nome") String nome, ToolContext context) {
        try {
            CarteiraDomain carteira = useCase.renomear(usuarioId(context), carteiraId, nome);
            return "Carteira renomeada para " + carteira.getNome() + ".";
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "excluirMinhaCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Exclui a carteira e seus lançamentos somente quando o usuário solicitar expressamente e " +
            "informar o ID.")
    public String excluir(@ToolParam(description = "ID da carteira") Long carteiraId, ToolContext context) {
        try {
            useCase.excluir(usuarioId(context), carteiraId);
            return "Carteira e lançamentos excluídos.";
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }

    @Tool(name = "registrarLancamentoCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = """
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

    public Optional<String> responderCriacao(Long usuarioId, String mensagem, boolean aguardando) {
        if (mensagem == null) {
            return Optional.empty();
        }
        String texto = normalizarNome(mensagem).replaceAll("[.!?]+$", "").strip();
        if (aguardando && texto.matches("(?:cancelar|cancele|cancela|desisti|nao|deixa pra la)")) {
            return Optional.of("Tudo bem, não criei nenhuma carteira. Como posso ajudar agora?");
        }
        var nome = extrairNome(mensagem, aguardando);
        if (nome.isPresent()) {
            return Optional.of(criar(nome.get(), new ToolContext(Map.of(
                "usuarioId", usuarioId, "mensagemUsuario", mensagem, "aguardandoNomeCarteira", aguardando))));
        }
        if (texto.matches("^(?:eu )?(?:quero |gostaria de |preciso |pode )?(?:criar|crie|cadastrar|cadastre|abrir|abra|" +
                "montar|monte) (?:uma |a |minha )?carteira$")) {
            return Optional.of(PEDIR_NOME);
        }
        if (aguardando && texto.matches("(?:sim|ok|pode|tanto faz|qualquer nome)")) {
            return Optional.of(PEDIR_NOME);
        }
        return Optional.empty();
    }

    public Optional<String> executarAlteracao(Long usuarioId, String mensagem) {
        if (mensagem == null) {
            return Optional.empty();
        }
        var contexto = new ToolContext(Map.of("usuarioId", usuarioId));
        var excluir = EXCLUIR.matcher(mensagem.strip());
        if (excluir.matches()) {
            return Optional.of(excluir(Long.valueOf(excluir.group(1)), contexto));
        }
        var renomear = RENOMEAR.matcher(mensagem.strip());
        if (renomear.matches()) {
            return Optional.of(renomear(Long.valueOf(renomear.group(1)), renomear.group(2).strip(), contexto));
        }
        return Optional.empty();
    }

    public Optional<String> executarLancamento(Long usuarioId, String mensagem) {
        if (mensagem == null) {
            return Optional.empty();
        }
        var match = PEDIDO_LANCAMENTO.matcher(mensagem.strip());
        if (!match.matches()) {
            return Optional.empty();
        }
        try {
            var tipo = match.group(1).equalsIgnoreCase("compra") ? TipoOperacaoEnum.ENTRADA : TipoOperacaoEnum.SAIDA;
            useCase.registrarLancamento(usuarioId, Long.valueOf(match.group(5)), match.group(3), tipo,
                    Integer.valueOf(match.group(2)), new BigDecimal(match.group(4).replace(',', '.')), null);
            return Optional.of("Lançamento registrado na carteira.");
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return Optional.of(exception.getMessage());
        } catch (NumberFormatException exception) {
            return Optional.of("Quantidade ou ID fora do limite permitido.");
        }
    }

    private String normalizarNome(String valor) {
        return Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip();
    }

    private Optional<String> extrairNome(String mensagem, boolean aguardando) {
        if (mensagem == null) {
            return Optional.empty();
        }
        String nome = mensagem.strip();
        if (!aguardando) {
            var pedido = PEDIDO_CRIACAO.matcher(nome);
            if (!pedido.matches()) {
                return Optional.empty();
            }
            nome = pedido.group(1);
        } else {
            nome = nome.replaceFirst("(?iu)^(?:pode ser|quero chamar de|vamos chamar de|o nome (?:vai ser|é|e))\\s+", "")
                    .replaceFirst("(?iu)^(?:nome|o nome)\\s*:\\s*", "");
        }
        nome = nome.replaceAll("[.!]+$", "").strip().replaceFirst("(?iu)\\s+(?:para mim|por favor)$", "")
                .replaceAll("^[\"“]|[\"”]$", "").strip();
        String normal = normalizarNome(nome);
        if (normal.matches("^(nao|sim|ok|pode|oi|ola|tanto faz|qualquer nome|cancelar|cancele|cancela|desisti|deixa pra la)$")
                || normal.matches(".*\\b(crie|criar|cadastre|cadastrar|qual|quanto|como|consulte|consultar|mostre|liste|adicione|" +
                        "coloque|cancele|cancelar|exclua|excluir|compre|comprar|venda|vender|registre|registrar|" +
                        "renomeie|altere|nao)\\b.*")
                || normal.matches("^(?:me (?:diga|mostre|informe)|(?:o |a )?(?:preco|valor|cotacao))\\b.*")
                || nome.length() > 255 || !nome.matches("[\\p{L}\\p{N} _.-]+")) {
            return Optional.empty();
        }
        return Optional.of(nome);
    }

    private boolean nomeInformado(String nome, ToolContext context) {
        if (nome == null || context == null || !(context.getContext().get("mensagemUsuario") instanceof String mensagem)) {
            return false;
        }
        return extrairNome(mensagem,
                Boolean.TRUE.equals(context.getContext().get("aguardandoNomeCarteira")))
                .map(informado -> normalizarNome(informado)
                        .equals(normalizarNome(nome))).orElse(false);
    }
}
