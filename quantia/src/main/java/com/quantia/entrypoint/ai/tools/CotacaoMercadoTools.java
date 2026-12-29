package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.ValidadorPreco;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.FechamentoDomain;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class CotacaoMercadoTools {
    private static final Pattern TICKER = Pattern.compile("(?:[A-Z][A-Z0-9]{3}[0-9]{1,2}F?|[A-Z]{1,6}(?:[.\\-][A-Z0-9]{1,5})?|\\^[A-Z0-9]{1,10})");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private final CotacaoMercadoUseCase useCase;
    private final MercadoPort mercado;

    public CotacaoMercadoTools(CotacaoMercadoUseCase useCase, MercadoPort mercado) {
        this.useCase = useCase;
        this.mercado = mercado;
    }

    @Tool(name = "consultarCotacao", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Consulta preço real por nome ORIGINAL da empresa ou ticker no Brasil ou exterior."
            + " Execute imediatamente quando pedirem preço, sem pedir autorização. Nunca invente ou corrija ticker."
            + " Omita nomeOuTicker para o ativo selecionado. Para fechamento use consultarFechamento.")
    public String consultarComContexto(
            @ToolParam(required = false, description = "Nome ou ticker exatamente como o usuário informou") String nomeOuTicker,
            ToolContext contexto) {
        prepararBolsa(nomeOuTicker, contexto);
        return proteger(() -> resolver(nomeOuTicker, contexto, codigo -> cotar(codigo, contexto)));
    }

    @Tool(name = "pesquisarAtivosMercado", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Pesquisa empresas e tickers reais no Brasil e exterior, mesmo sem cadastro local."
            + " Use para saber mais sobre uma empresa, descobrir ticker ou corrigir código não encontrado.")
    public String pesquisarAtivos(
            @ToolParam(description = "Nome original da empresa ou código informado, sem inventar ticker") String nomeOuTicker,
            ToolContext contexto) {
        prepararBolsa(nomeOuTicker, contexto);
        return proteger(() -> {
            String termo = termo(nomeOuTicker, contexto);
            if (termo == null) {
                return "Sobre qual empresa você quer saber?";
            }
            List<AtivoEncontradoDomain> ativos = buscar(termo, contexto);
            if (ativos.isEmpty()) {
                return naoEncontrado(termo);
            }
            return "Ativos encontrados para " + termo + ":\n" + opcoes(ativos)
                    + "\nEsses são dados da pesquisa de mercado; não exigem cadastro no seu catálogo."
                    + (ativos.size() > 1 ? " Informe o ticker ou a bolsa desejada para consultar o preço." : "");
        });
    }

    @Tool(name = "consultarFechamento", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Consulta preço de fechamento de uma sessão diária encerrada no Brasil ou exterior."
            + " data: hoje, ontem ou YYYY-MM-DD. Omita data para último pregão encerrado."
            + " Não confunda última cotação, fechamento anterior e preço ajustado.")
    public String consultarFechamento(
            @ToolParam(required = false, description = "Nome original da empresa ou ticker; omita para ativo selecionado") String nomeOuTicker,
            @ToolParam(required = false, description = "hoje, ontem, YYYY-MM-DD, ou ausente para último fechamento") String data,
            ToolContext contexto) {
        prepararBolsa(nomeOuTicker, contexto);
        return proteger(() -> {
            LocalDate dia = interpretarData(data);
            if (dia != null && dia.isAfter(LocalDate.now(ZoneId.of("America/Sao_Paulo")))) {
                return "Essa data está no futuro. Não existe fechamento confirmado para ela.";
            }
            return resolver(nomeOuTicker, contexto, codigo -> {
                FechamentoDomain fechamento = mercado.consultarFechamento(codigo, dia);
                if (fechamento == null || !codigo.equalsIgnoreCase(fechamento.ativo())
                        || !ValidadorPreco.valido(fechamento.preco(), 4, 15) || fechamento.data() == null
                        || fechamento.moeda() == null || (dia != null && !dia.equals(fechamento.data()))) {
                    return "Não há fechamento confirmado para " + codigo + (dia == null ? "" : " em " + dia)
                            + ". O pregão pode estar em andamento, não ter ocorrido nessa data ou a fonte ainda não"
                            + " publicou o fechamento. Não vou substituir por uma cotação de outro dia.";
                }
                if (!bolsaAceita(fechamento.bolsa(), bolsa(contexto))) {
                    return "O ativo " + codigo + " pertence à bolsa " + seguro(fechamento.bolsa())
                            + ", diferente do mercado solicitado. Informe o ticker do mercado desejado.";
                }
                selecionar(codigo, contexto);
                return "%s: fechamento de %s = %s\nBolsa: %s. Fonte: %s."
                        .formatted(codigo, fechamento.data().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            valor(fechamento.preco(), fechamento.moeda(), fechamento.unidade()), seguro(fechamento.bolsa()), fechamento.fonte());
            });
        });
    }

    private String resolver(String nome, ToolContext contexto, java.util.function.Function<String, String> consulta) {
        String termo = termo(nome, contexto);
        if (termo == null) {
            return "Informe o ticker ou nome da empresa.";
        }
        String codigo = termo.toUpperCase(Locale.ROOT);
        // Palavras minúsculas são pesquisadas como nome, não como ticker americano presumido.
        if (TICKER.matcher(codigo).matches() && (termo.equals(codigo) || codigo.matches(".*[0-9].*"))) {
            try {
                return consulta.apply(codigo);
            } catch (HttpClientErrorException.NotFound | ResourceNotFoundException exception) {
                // Um ticker digitado não é trocado automaticamente por outro código.
                List<AtivoEncontradoDomain> alternativas = buscar(termo, contexto).stream()
                        .filter(a -> !a.ticket().equalsIgnoreCase(codigo)).toList();
                return naoEncontrado(termo) + (alternativas.isEmpty() ? "" : "\nResultados da pesquisa:\n" + opcoes(alternativas));
            }
        }
        List<AtivoEncontradoDomain> ativos = buscar(termo, contexto);
        if (ativos.isEmpty()) {
            return naoEncontrado(termo);
        }
        if (bolsa(contexto) == null) {
            // Para um nome sem bolsa, prioriza os papéis locais usuais; a pesquisa descritiva continua global.
            var locais = ativos.stream().filter(a -> bolsaAceita(a.bolsa(), "B3")
                    && a.ticket().matches("[A-Z][A-Z0-9]{3}[0-9]{1,2}F?")).toList();
            if (!locais.isEmpty()) {
                ativos = locais;
            }
        }
        if (ativos.size() > 1) {
            return "Encontrei estas opções:\n" + opcoes(ativos) + "\nInforme o ticker desejado.";
        }
        var ativo = ativos.getFirst();
        return ativo.nome() + " (" + ativo.ticket() + ")\n" + consulta.apply(ativo.ticket());
    }

    private List<AtivoEncontradoDomain> buscar(String termo, ToolContext contexto) {
        List<AtivoEncontradoDomain> encontrados = mercado.buscarAtivos(termo);
        var codigos = encontrados.stream().map(a -> a.ticket().toUpperCase(Locale.ROOT)).collect(Collectors.toSet());
        var ativos = encontrados.stream().filter(a -> !a.ticket().matches("[A-Z][A-Z0-9]{3}[0-9]{1,2}F")
                || !codigos.contains(a.ticket().substring(0, a.ticket().length() - 1)))
                .filter(a -> bolsaAceita(a.bolsa(), bolsa(contexto))).distinct().toList();
        var estado = ContextoFerramenta.estado(contexto);
        if (estado != null) {
            estado.termoMercado(termo);
            estado.opcoesAtivos(ativos);
        }
        return ativos;
    }

    private String cotar(String codigo, ToolContext contexto) {
        CotacaoDomain cotacao = useCase.consultarCotacao(codigo);
        if (!bolsaAceita(cotacao.getBolsa(), bolsa(contexto))) {
            return "O ativo " + codigo + " pertence à bolsa " + seguro(cotacao.getBolsa())
                    + ", diferente do mercado solicitado. Informe o ticker do mercado desejado.";
        }
        selecionar(cotacao.getAtivo(), contexto);
        ZoneId zona = ZoneId.of(cotacao.getFusoHorario());
        String aviso = "";
        if (contexto != null && contexto.getContext().get("mensagemOriginal") instanceof String original
                && original.toLowerCase(Locale.ROOT).contains("hoje")
                && !cotacao.getData().toInstant().atZone(zona).toLocalDate().equals(LocalDate.now(zona))) {
            aviso = "Não confirmei cotação de hoje; esta é a última disponível na fonte.\n";
        }
        return aviso + ("%s: %s\nHorário da última cotação: %s (%s)\nBolsa: %s. Fonte: %s."
                + " O preço pode estar atrasado. O fechamento diário não foi confirmado.")
                .formatted(cotacao.getAtivo(), valor(cotacao.getPreco(), cotacao.getMoeda(), cotacao.getUnidade()),
                    DATA.format(cotacao.getData().toInstant().atZone(zona)), zona.getId(),
                    seguro(cotacao.getBolsa()), cotacao.getFonte());
    }

    private String termo(String informado, ToolContext contexto) {
        var estado = ContextoFerramenta.estado(contexto);
        String termo = informado;
        if (termo == null || termo.isBlank()) {
            termo = estado == null ? null : estado.ticketMercado() != null ? estado.ticketMercado() : estado.termoMercado();
        }
        if (termo == null || termo.isBlank()) {
            return null;
        }
        if (termo.length() > 120 || termo.contains("\n")) {
            throw new BadRequestException("Informe apenas o nome da empresa ou ticker, com até 120 caracteres.");
        }
        return termo.strip();
    }

    private static void selecionar(String codigo, ToolContext contexto) {
        var estado = ContextoFerramenta.estado(contexto);
        if (estado != null) {
            estado.ticketMercado(codigo);
            estado.termoMercado(codigo);
        }
    }

    private static LocalDate interpretarData(String data) {
        if (data == null || data.isBlank()) {
            return null;
        }
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        return switch (data.strip().toLowerCase(Locale.ROOT)) {
            case "hoje" -> hoje;
            case "ontem" -> hoje.minusDays(1);
            default -> {
                try {
                    yield LocalDate.parse(data);
                } catch (DateTimeParseException exception) {
                    throw new BadRequestException("Informe a data do fechamento no formato YYYY-MM-DD.");
                }
            }
        };
    }

    private static String opcoes(List<AtivoEncontradoDomain> ativos) {
        return ativos.stream().limit(8).map(a -> a.ticket() + " — " + a.nome() + " | Bolsa: " + seguro(a.bolsa())
                + (a.tipo() == null ? "" : " | Tipo: " + a.tipo())
                + (a.setor() == null ? "" : " | Setor: " + a.setor()) + " | Fonte: " + seguro(a.fonte()))
                .collect(Collectors.joining("\n"));
    }

    private static String valor(BigDecimal preco, String moeda, String unidade) {
        if ("PONTOS".equals(unidade)) {
            return preco.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',') + " pontos";
        }
        String sigla = "BRL".equals(moeda) ? "R$" : "USD".equals(moeda) ? "US$" : seguro(moeda);
        return sigla + " " + preco.setScale(Math.max(2, Math.min(4, preco.scale())), RoundingMode.HALF_UP)
                .toPlainString().replace('.', ',');
    }

    private static String seguro(String texto) {
        return texto == null || texto.isBlank() ? "não informada" : texto;
    }

    private static void prepararBolsa(String termo, ToolContext contexto) {
        var estado = ContextoFerramenta.estado(contexto);
        String solicitada = bolsaNaMensagem(contexto);
        if (estado != null && (termo != null || solicitada != null)) {
            estado.bolsaMercado(solicitada);
        }
    }

    private static String bolsa(ToolContext contexto) {
        String atual = bolsaNaMensagem(contexto);
        var estado = ContextoFerramenta.estado(contexto);
        return atual != null ? atual : estado == null ? null : estado.bolsaMercado();
    }

    private static String bolsaNaMensagem(ToolContext contexto) {
        if (contexto == null || !(contexto.getContext().get("mensagemOriginal") instanceof String original)) {
            return null;
        }
        String mensagem = original.toLowerCase(Locale.ROOT);
        if (mensagem.matches("(?s).*\\b(?:nasdaq|nasdarq)\\b.*")) {
            return "NASDAQ";
        }
        if (mensagem.matches("(?s).*\\bnyse\\b.*")) {
            return "NYSE";
        }
        if (mensagem.matches("(?s).*\\b(?:b3|brasil|brasileir[oa])\\b.*")) {
            return "B3";
        }
        if (mensagem.matches("(?s).*\\b(?:eua|americana|americano|estados unidos)\\b.*")) {
            return "EUA";
        }
        return null;
    }

    private static boolean bolsaAceita(String bolsa, String filtro) {
        if (filtro == null) {
            return true;
        }
        String nome = bolsa == null ? "" : java.text.Normalizer.normalize(bolsa, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
        boolean b3 = nome.contains("B3") || nome.contains("SAO PAULO") || nome.equals("SAO");
        return switch (filtro) {
            case "B3" -> b3;
            case "NASDAQ" -> nome.contains("NASDAQ") || nome.equals("NMS") || nome.equals("NCM") || nome.equals("NGM");
            case "NYSE" -> nome.contains("NYSE") || nome.equals("NYQ");
            case "EUA" -> nome.contains("NASDAQ") || nome.contains("NYSE") || nome.matches("NMS|NCM|NGM|NYQ|PCX");
            default -> false;
        };
    }

    private static String naoEncontrado(String termo) {
        return "Não encontrei cotação para " + termo + ". Confira o ticker ou nome e tente novamente."
                + " Isso não confirma que o ativo seja inválido ou não exista.";
    }

    private static String proteger(Supplier<String> acao) {
        try {
            return acao.get();
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        } catch (HttpClientErrorException exception) {
            return exception.getStatusCode().value() == 429
                ? "A fonte de mercado está com limite de consultas. Tente novamente mais tarde."
                : "Não consegui consultar a fonte de mercado. Verifique a configuração e o acesso à API.";
        } catch (RestClientException exception) {
            return "A fonte de mercado está indisponível no momento. Tente novamente mais tarde.";
        }
    }
}
