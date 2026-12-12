package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.ai.EstadoConversa;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
import com.quantia.infrastructure.tasks.OperacoesIdempotentes;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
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

    private static final Pattern NOME_CARTEIRA_NA_MENSAGEM = Pattern.compile(
            "(?iu)\\b(?:na|da|pela) carteira (?!de id\\b|id\\b)([\\p{L}\\p{N} _.-]{1,80}?)(?=[.!?,;]|$)");

    private final CarteiraUsuarioUseCase useCase;

    @Autowired(required = false)
    private OperacoesIdempotentes operacoes;

    private String executar(String chave, Supplier<String> acao) {
        return operacoes == null ? acao.get() : operacoes.executar(chave, acao);
    }

    private String chave(Object... valores) {
        return Arrays.stream(valores).map(String::valueOf)
                .map(v -> v.length() + ":" + v).collect(Collectors.joining("|"));
    }

    private void selecionarCarteira(ToolContext contexto, CarteiraDomain carteira) {
        var estado = ResultadoFerramenta.estado(contexto);
        if (estado != null) {
            estado.carteira(carteira.getId(), carteira.getNome());
        }
    }

    private Long resolverCarteira(Long id, String nome, ToolContext contexto) {
        String nomeExplicito = null;
        if (contexto != null && contexto.getContext().get("mensagemUsuario") instanceof String mensagem) {
            var encontrado = NOME_CARTEIRA_NA_MENSAGEM.matcher(mensagem);
            if (encontrado.find()) {
                nomeExplicito = encontrado.group(1).strip();
            }
        }
        if (nomeExplicito == null && id != null) {
            return id;
        }
        String nomeParaBusca = nomeExplicito != null ? nomeExplicito : nome;
        if (nomeParaBusca != null && !nomeParaBusca.isBlank()) {
            var encontradas = useCase.listarResumo(usuarioId(contexto)).stream()
                    .filter(c -> normalizarNome(c.getNome()).equals(normalizarNome(nomeParaBusca))).toList();
            if (encontradas.size() != 1) {
                throw new BadRequestException(encontradas.isEmpty()
                        ? "Não encontrei essa carteira. Qual carteira você quer usar?"
                        : "Há mais de uma carteira com esse nome. Informe o ID desejado.");
            }
            selecionarCarteira(contexto, encontradas.getFirst());
            return encontradas.getFirst().getId();
        }
        var estado = ResultadoFerramenta.estado(contexto);
        return estado == null ? null : estado.carteiraId();
    }

    public CarteiraUsuarioTools(CarteiraUsuarioUseCase useCase) {
        this.useCase = useCase;
    }

    @Tool(name = "listarMinhasCarteiras",
            returnDirect = false, resultConverter = RespostaTextoConverter.class,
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
            returnDirect = false, resultConverter = RespostaTextoConverter.class,
            description = "Consulta as posições de uma carteira pelo ID.")
    public String consultar(@ToolParam(required = false, description = "ID da carteira, se conhecido") Long carteiraId,
                            @ToolParam(required = false, description = "Nome da carteira informado pelo usuário") String nomeCarteira,
                            ToolContext context) {
        try {
            carteiraId = resolverCarteira(carteiraId, nomeCarteira, context);
            if (carteiraId == null) {
                return ResultadoFerramenta.faltantes(context, "consultarMinhaCarteira", "Qual carteira você quer consultar?");
            }
            var carteira = useCase.consultarPosicoes(usuarioId(context), carteiraId);
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null) {
                estado.carteira(carteira.id(), carteira.nome());
            }
            if (carteira.posicoes().isEmpty()) {
                return "A carteira " + carteira.nome() + " ainda não tem posições.";
            }
            String posicoes = carteira.posicoes().stream()
                    .map(posicao -> posicao.ticket() + ": " + posicao.quantidade().stripTrailingZeros().toPlainString()
                            + " unidade(s)")
                    .collect(Collectors.joining("\n"));
            return "Carteira " + carteira.nome() + ":\n" + posicoes;
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return "Carteira não encontrada.";
        }
    }

    public String consultar(Long carteiraId, ToolContext context) {
        return consultar(carteiraId, null, context);
    }

    @Tool(name = "criarCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Cria uma carteira somente quando o usuário solicitar e informar o nome.")
    public String criar(@ToolParam(description = "Nome da carteira") String nome, ToolContext context) {
        if (!nomeInformado(nome, context)) {
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null) {
                estado.aguardarNome();
            }
            return ResultadoFerramenta.faltantes(context, "criarCarteira", PEDIR_NOME);
        }
        try {
            String resposta = executar(chave("criarCarteira", nome), () -> {
                CarteiraDomain carteira = useCase.criar(usuarioId(context), nome);
                selecionarCarteira(context, carteira);
                return "Carteira " + carteira.getNome() + " criada com ID " + carteira.getId() + ".";
            });
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null) {
                estado.concluir();
            }
            return ResultadoFerramenta.sucesso(context, "criarCarteira", resposta);
        } catch (BadRequestException exception) {
            return ResultadoFerramenta.erro(context, "criarCarteira", exception.getMessage());
        }
    }

    @Tool(name = "renomearMinhaCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Altera o nome de uma carteira do usuário quando ele informar o ID e o novo nome.")
    public String renomear(@ToolParam(description = "ID da carteira") Long carteiraId,
                           @ToolParam(description = "Novo nome") String nome, ToolContext context) {
        try {
            String resposta = executar(chave("renomearMinhaCarteira", carteiraId, nome), () -> {
                CarteiraDomain carteira = useCase.renomear(usuarioId(context), carteiraId, nome);
                selecionarCarteira(context, carteira);
                return "Carteira renomeada para " + carteira.getNome() + ".";
            });
            return ResultadoFerramenta.sucesso(context, "renomearMinhaCarteira", resposta);
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return ResultadoFerramenta.erro(context, "renomearMinhaCarteira", exception.getMessage());
        }
    }

    @Tool(name = "excluirMinhaCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Exclui a carteira e seus lançamentos somente quando o usuário solicitar expressamente e " +
                    "informar o ID.")
    public String excluir(@ToolParam(description = "ID da carteira") Long carteiraId, ToolContext context) {
        try {
            String resposta = executar(chave("excluirMinhaCarteira", carteiraId), () -> {
                useCase.excluir(usuarioId(context), carteiraId);
                return "Carteira e lançamentos excluídos.";
            });
            var estado = ResultadoFerramenta.estado(context);
            if (estado != null && carteiraId.equals(estado.carteiraId())) {
                estado.carteira(null, null);
            }
            return ResultadoFerramenta.sucesso(context, "excluirMinhaCarteira", resposta);
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return ResultadoFerramenta.erro(context, "excluirMinhaCarteira", exception.getMessage());
        }
    }

    @Tool(name = "registrarLancamentoCarteira",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Registra compra/venda solicitada pelo usuário. Aceita dados parciais e guarda a tarefa para perguntar pelos campos faltantes. Não invente campos. Aceita carteira pelo nome ou ID e data informada pelo usuário.")
    public String registrar(@ToolParam(required = false, description = "ID da carteira conhecida") Long carteiraId,
                            @ToolParam(required = false, description = "Nome da carteira informado pelo usuário") String nomeCarteira,
                            @ToolParam(required = false, description = "Ticker explícito ou já selecionado") String ticket,
                            @ToolParam(required = false, description = "ENTRADA para compra ou SAIDA para venda") TipoOperacaoEnum tipo,
                            @ToolParam(required = false, description = "Quantidade informada, nunca estime") Integer quantidade,
                            @ToolParam(required = false, description = "Preço unitário informado pelo usuário") BigDecimal precoUnitario,
                            @ToolParam(required = false, description = "Data informada: hoje, ontem, anteontem, yyyy-MM-dd ou yyyy-MM-ddTHH:mm:ss. Omita se não informada.") String data,
                            ToolContext context) {
        var estado = ResultadoFerramenta.estado(context);
        try {
            Long id = resolverCarteira(carteiraId, nomeCarteira, context);
            LocalDateTime dataInformada = interpretarData(data, context);
            if (estado != null) {
                if (id != null) {
                    estado.carteira(id, nomeCarteira);
                }
                estado.ticket(ticket);
                estado.lancamento(tipo, quantidade, precoUnitario, dataInformada);
                ticket = estado.ticket();
                tipo = estado.tipo();
                quantidade = estado.quantidade();
                precoUnitario = estado.preco();
                dataInformada = estado.data();
            }
            var faltantes = new ArrayList<String>();
            if (id == null) {
                faltantes.add("carteira");
            }
            if (ticket == null || ticket.isBlank()) {
                faltantes.add("ticker");
            }
            if (tipo == null) {
                faltantes.add("compra ou venda");
            }
            if (quantidade == null) {
                faltantes.add("quantidade");
            }
            if (precoUnitario == null) {
                faltantes.add("preço por unidade");
            }
            if (!faltantes.isEmpty()) {
                return ResultadoFerramenta.faltantes(context, "registrarLancamentoCarteira",
                        "Para registrar a operação, informe: " + String.join(", ", faltantes) + ".");
            }
            final String tickerFinal = ticket;
            final var tipoFinal = tipo;
            final Integer quantidadeFinal = quantidade;
            final BigDecimal precoFinal = precoUnitario;
            final LocalDateTime dataFinal = dataInformada;
            String resposta = executar(chave("registrarLancamentoCarteira", id, ticket, tipo, quantidade, precoUnitario, dataInformada), () -> {
                useCase.registrarLancamento(usuarioId(context), id, tickerFinal, tipoFinal, quantidadeFinal, precoFinal, dataFinal);
                return "Lançamento registrado na carteira.";
            });
            if (estado != null) {
                estado.concluir();
            }
            return ResultadoFerramenta.sucesso(context, "registrarLancamentoCarteira", resposta);
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return ResultadoFerramenta.erro(context, "registrarLancamentoCarteira", exception.getMessage());
        }
    }

    public String registrar(Long carteiraId, String ticket, TipoOperacaoEnum tipo, Integer quantidade,
                            BigDecimal precoUnitario, ToolContext context) {
        return registrar(carteiraId, null, ticket, tipo, quantidade, precoUnitario, null, context);
    }

    private LocalDateTime interpretarData(String valor, ToolContext contexto) {
        // Datas relativas explícitas na mensagem têm precedência sobre conversões propostas pelo modelo.
        String mensagem = contexto != null && contexto.getContext().get("mensagemUsuario") instanceof String texto
                ? normalizarNome(texto) : "";
        var relativa = Pattern.compile("\\b(anteontem|ontem|hoje)\\b").matcher(mensagem);
        if (relativa.find()) {
            String referencia = relativa.group(1);
            if (relativa.find()) {
                throw new BadRequestException("Você mencionou mais de uma data. Qual foi a data desta operação?");
            }
            return dataRelativa(referencia);
        }
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpa = valor.strip().replaceAll("^[\"'“]|[\"'”]$", "")
                .replaceAll("[.!?]+$", "").strip();
        String normalizada = normalizarNome(limpa);
        if (normalizada.matches("(?:null|undefined|nao informad[oa]|nao especificad[oa]|nenhuma?)")) {
            return null;
        }
        if (normalizada.matches("(?:hoje|ontem|anteontem)")) {
            return dataRelativa(normalizada);
        }
        try {
            if (limpa.matches("[0-9]{2}/[0-9]{2}/[0-9]{4}")) {
                return LocalDate.parse(limpa, DateTimeFormatter.ofPattern("dd/MM/uuuu")
                        .withResolverStyle(ResolverStyle.STRICT)).atStartOfDay();
            }
            if (limpa.length() == 10) {
                return LocalDate.parse(limpa).atStartOfDay();
            }
            String iso = limpa.replaceFirst("^([0-9]{4}-[0-9]{2}-[0-9]{2}) ", "$1T");
            try {
                return OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
            } catch (DateTimeParseException semOffset) {
                return LocalDateTime.parse(iso);
            }
        } catch (DateTimeParseException exception) {
            throw new BadRequestException("Qual foi a data da operação? Informe no formato dia/mês/ano ou uma data ISO.");
        }
    }

    private LocalDateTime dataRelativa(String referencia) {
        return switch (referencia) {
            case "hoje" -> LocalDateTime.now();
            case "ontem" -> LocalDate.now().minusDays(1).atStartOfDay();
            case "anteontem" -> LocalDate.now().minusDays(2).atStartOfDay();
            default -> throw new IllegalArgumentException("Referência de data inválida");
        };
    }

    private Long usuarioId(ToolContext context) {
        if (context == null || context.getContext() == null
                || !(context.getContext().get("usuarioId") instanceof Number id) || id.longValue() <= 0) {
            throw new IllegalStateException("Usuário não identificado");
        }
        return id.longValue();
    }

    public Optional<String> responderCriacao(Long usuarioId, String mensagem, boolean aguardando) {
        return responderCriacao(usuarioId, mensagem, aguardando, null);
    }

    public Optional<String> responderCriacao(Long usuarioId, String mensagem, boolean aguardando, EstadoConversa estado) {
        if (mensagem == null) {
            return Optional.empty();
        }
        String texto = normalizarNome(mensagem).replaceAll("[.!?]+$", "").strip();
        if (aguardando && texto.matches("(?:cancelar|cancele|cancela|desisti|nao|deixa pra la|mudei de ideia|esquece|esqueca)")) {
            return Optional.of("Tudo bem, não criei nenhuma carteira. Como posso ajudar agora?");
        }
        var nome = extrairNome(mensagem, aguardando);
        if (nome.isPresent()) {
            var valores = new HashMap<String, Object>(Map.of("usuarioId", usuarioId,
                    "mensagemUsuario", mensagem, "aguardandoNomeCarteira", aguardando));
            if (estado != null) {
                valores.put("estadoConversa", estado);
            }
            return Optional.of(criar(nome.get(), new ToolContext(valores)));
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
        return executarLancamento(usuarioId, mensagem, null);
    }

    public Optional<String> executarLancamento(Long usuarioId, String mensagem, EstadoConversa estado) {
        if (mensagem == null) {
            return Optional.empty();
        }
        var match = PEDIDO_LANCAMENTO.matcher(mensagem.strip());
        if (!match.matches()) {
            return Optional.empty();
        }
        try {
            var tipo = match.group(1).equalsIgnoreCase("compra") ? TipoOperacaoEnum.ENTRADA : TipoOperacaoEnum.SAIDA;
            var valores = new HashMap<String, Object>(Map.of("usuarioId", usuarioId));
            if (estado != null) {
                valores.put("estadoConversa", estado);
            }
            return Optional.of(registrar(Long.valueOf(match.group(5)), match.group(3), tipo,
                    Integer.valueOf(match.group(2)), new BigDecimal(match.group(4).replace(',', '.')),
                    new ToolContext(valores)));
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return Optional.of(exception.getMessage());
        } catch (NumberFormatException exception) {
            return Optional.of("Quantidade ou ID fora do limite permitido.");
        }
    }

    private String normalizarNome(String valor) {
        return Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip();
    }

    public boolean interrompeCriacao(String mensagem) {
        if (mensagem == null) {
            return false;
        }
        String texto = normalizarNome(mensagem).replaceAll("[.!?]+$", "").strip();
        if (texto.matches("^(?:nome\\s*:|o nome\\s*:|pode ser |quero chamar de |vamos chamar de |o nome (?:vai ser|e) ).*")) {
            return false;
        }
        return texto.matches(".*\\b(carteiras?|alertas?|investimentos?|cotacao|preco|valor|ticker|acao|acoes)\\b.*")
                || texto.matches("^(quero ver|quero saber|me mostre|me diga|qual|quanto|como|liste|mostre|consulte|registre|compre|venda|renomeie|exclua)\\b.*")
                || texto.matches("(?i)[a-z]{4}[0-9]{1,2}f?")
                || texto.matches("(?:bom dia|boa tarde|boa noite|mudei de ideia|esquece|esqueca)");
    }

    private Optional<String> extrairNome(String mensagem, boolean aguardando) {
        if (mensagem == null) {
            return Optional.empty();
        }
        String nome = mensagem.strip();
        if (aguardando && interrompeCriacao(mensagem)) {
            return Optional.empty();
        }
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
