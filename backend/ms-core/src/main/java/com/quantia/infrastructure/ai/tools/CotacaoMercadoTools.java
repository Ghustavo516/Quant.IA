package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.brapi.BrapiConsultaAtivoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.text.Normalizer;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class CotacaoMercadoTools {

    private static final DateTimeFormatter DATA_BRASIL = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")
            .withZone(ZoneId.of("America/Sao_Paulo"));

    private static final Pattern TICKER = Pattern.compile("(?i)^[a-z]{4}[0-9]{1,2}f?$");

    private static final Pattern NOME_EMPRESA = Pattern.compile(
            "(?iu)\\b(?:a[cç][aã]o|a[cç][oõ]es|empresa)\\s+(?:da|de|do)\\s+([\\p{L}0-9.-]+(?:\\s+(?!(?:hoje|" +
                    "agora|atualmente)\\b)[\\p{L}0-9.-]+){0,3})");

    private static final Pattern PRECO_POR_NOME = Pattern.compile(
            "(?iu)^(?:qual (?:[eé] )?(?:o |a )?|consulte (?:o |a )?)?(?:pre[cç]o|valor|cota[cç][aã]o)\\s+(?:de|" +
                    "da|do)\\s+(.+?)(?:\\s+(?:hoje|agora|atualmente))?[.!?]*$");

    private final CotacaoUseCase useCase;

    private final BrapiConsultaAtivoUseCase brapi;

    private final LinkedHashMap<String, Sessao> sessoes = new LinkedHashMap<>(16, .75f, true);

    public CotacaoMercadoTools(CotacaoUseCase useCase, BrapiConsultaAtivoUseCase brapi) {
        this.useCase = useCase;
        this.brapi = brapi;
    }

    private String chave(ToolContext contexto) {
        if (contexto == null) {
            return null;
        }
        Object id = contexto.getContext().get("conversationId");
        if (id != null) {
            return id.toString();
        }
        Object usuario = contexto.getContext().get("usuarioId");
        return usuario == null ? null : "usuario:" + usuario;
    }

    private synchronized Sessao sessao(ToolContext contexto) {
        sessoes.values().removeIf(sessao -> System.currentTimeMillis() - sessao.acesso() >= 1_800_000);
        return sessoes.get(chave(contexto));
    }

    private synchronized void lembrar(ToolContext contexto, List<AtivoEncontradoDomain> opcoes, String escolhido) {
        lembrar(contexto, opcoes, escolhido, null);
    }

    private synchronized void lembrar(ToolContext contexto, List<AtivoEncontradoDomain> opcoes, String escolhido,
                                      String tickerSolicitado) {
        String chave = chave(contexto);
        if (chave == null) {
            return;
        }
        sessao(contexto);
        sessoes.put(chave, new Sessao(List.copyOf(opcoes), escolhido, tickerSolicitado, System.currentTimeMillis()));
        while (sessoes.size() > 200) {
            sessoes.remove(sessoes.keySet().iterator().next());
        }
    }

    public synchronized void limpar(ToolContext contexto) {
        sessoes.remove(chave(contexto));
    }

    public Optional<String> continuar(String mensagem, ToolContext contexto) {
        Sessao sessao = sessao(contexto);
        if (sessao == null || mensagem == null) {
            return Optional.empty();
        }
        String texto = normalizar(mensagem).replaceAll("[?!.]+$", "").strip().replaceAll("\\s+", " ");
        if (texto.matches("(?:CANCELAR|CANCELE|CANCELA|ESQUECE|ESQUECA|DEIXA PRA LA)")) {
            limpar(contexto);
            return Optional.of("Consulta de cotação cancelada. Como posso ajudar agora?");
        }
        if (texto.matches("(?:A |ACAO )?(?:PREFERENCIAL|PN|ORDINARIA|ON)")) {
            boolean ordinaria = texto.endsWith("ORDINARIA") || texto.endsWith("ON");
            var classe = sessao.opcoes().stream()
                    .filter(ativo -> ativo.ticket().matches(ordinaria ? "[A-Z]{4}3" : "[A-Z]{4}[456]")).toList();
            if (classe.size() == 1) {
                return Optional.of(consultar(classe.getFirst().ticket(), contexto));
            }
            if (!classe.isEmpty()) {
                lembrar(contexto, classe, null);
            }
            return Optional.of(formatarOpcoes("essa classe de ação", classe.isEmpty() ? sessao.opcoes() : classe));
        }
        if (perguntaDeAcompanhamento(texto)) {
            if (sessao.tickerSolicitado() != null) {
                return Optional.of(respostaTickerNaoEncontrado(sessao.tickerSolicitado(), sessao.opcoes()));
            }
            if (sessao.escolhido() != null) {
                return Optional.of(consultar(sessao.escolhido(), contexto));
            }
            if (sessao.opcoes().size() == 1) {
                return Optional.of(consultar(sessao.opcoes().getFirst().ticket(), contexto));
            }
            return Optional.of(formatarOpcoes("a empresa escolhida", sessao.opcoes()));
        }
        if (sessao.tickerSolicitado() != null
                && texto.matches("(?:SIM|PODE|PODE CONSULTAR|CONSULTE|OK|SIM PODE)")) {
            if (sessao.opcoes().size() == 1) {
                return Optional.of(consultar(sessao.opcoes().getFirst().ticket(), contexto));
            }
            return Optional.of(formatarOpcoes("a empresa escolhida", sessao.opcoes()));
        }
        String escolha = texto.replaceFirst("^(?:FALO (?:DA|DO) |(?:A |O )?TICKER (?:E )?)", "");
        var exatos = sessao.opcoes().stream()
                .filter(ativo -> ativo.ticket().equalsIgnoreCase(escolha)).toList();
        if (exatos.size() == 1) {
            return Optional.of(consultar(exatos.getFirst().ticket(), contexto));
        }
        if (escolha.length() < 3 || !escolha.matches("[A-Z0-9. -]+")
                || escolha.matches(".*\\b(CRIE|CRIAR|CADASTRE|ADICIONE|EXCLUA|NAO|CANCELE|CARTEIRA|ALERTA|COMPRE|VENDA)\\b.*")) {
            return Optional.empty();
        }
        var palavras = palavrasEmpresa(escolha);
        if (palavras.isEmpty()) {
            return Optional.empty();
        }
        var filtrados = sessao.opcoes().stream().filter(ativo -> palavras.stream().allMatch(palavra -> normalizar(ativo.nome()).contains(palavra))).toList();
        if (filtrados.isEmpty()) {
            return Optional.empty();
        }
        if (filtrados.size() == 1) {
            lembrar(contexto, filtrados, null);
            return Optional.of(consultar(filtrados.getFirst().ticket(), contexto));
        }
        lembrar(contexto, filtrados, null);
        return Optional.of(formatarOpcoes(mensagem, filtrados));
    }

    public static boolean perguntaDeAcompanhamento(String mensagem) {
        if (mensagem == null) {
            return false;
        }
        String texto = Normalizer.normalize(mensagem, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .toUpperCase(Locale.ROOT).strip().replaceAll("[?!.]+$", "").strip().replaceAll("\\s+", " ");
        return texto.matches("(?:E )?(?:(?:QUAL (?:E )?)?(?:O |A )?(?:PRECO|VALOR|COTACAO)|QUANTO (?:CUSTA|VALE|ESTA|TA)(?: " +
                "CUSTANDO)?)(?: (?:DELA|DELE|DESSA ACAO))?(?: (?:AGORA|HOJE))?");
    }

    private List<String> palavrasEmpresa(String termo) {
        return Arrays.stream(normalizar(termo).split("[^A-Z0-9]+"))
                .filter(palavra -> !palavra.isBlank()
                        && !Set.of("BANCO", "BCO", "DO", "DA", "DE", "SA", "S", "A").contains(palavra)).toList();
    }

    @Tool(name = "consultarCotacao",
            returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Consulta uma cotação na Brapi. Aceita nome ou ticker informado pelo usuário e pode sugerir " +
                    "ativos para confirmação. A cotação pode estar atrasada.")
    public String consultarComContexto(@ToolParam(description = "Nome ou ticker exatamente como informado pelo usuário; não invente nem corrija o código") String ticket,
                                       ToolContext contexto) {
        limpar(contexto);
        String mensagem = contexto != null && contexto.getContext().get("mensagemUsuario") instanceof String texto ? texto : "";
        if (ticket != null && TICKER.matcher(ticket.strip()).matches()
                && !contemTicker(mensagem, ticket.strip())) {
            var nome = nomeNaPergunta(mensagem);
            if (nome.isEmpty()) {
                return "Para confirmar a cotação, informe o nome da empresa ou o ticker exato, como PETR4.";
            }
            return sugerirComSeguranca(nome.get(), contexto);
        }
        var nome = nomeNaPergunta(mensagem);
        if (nome.isPresent() && !TICKER.matcher(nome.get()).matches()) {
            return sugerirComSeguranca(nome.get(), contexto);
        }
        return consultar(ticket, contexto);
    }

    public String consultar(String ticket) {
        return consultar(ticket, null);
    }

    private String consultar(String ticket, ToolContext contexto) {
        try {
            if (ticket == null || ticket.isBlank() || ticket.strip().length() > 32) {
                return "Informe o nome da empresa ou um ticker válido para consultar a cotação.";
            }
            if (ticket.strip().contains(" ")) {
                return sugerirAtivos(ticket, contexto);
            }
            String tickerAtual = tickerAtual(ticket);
            var cotacao = useCase.consultaCotacao(tickerAtual);
            var anterior = sessao(contexto);
            lembrar(contexto, anterior == null ? List.of() : anterior.opcoes(), cotacao.getAtivo());
            var estado = ResultadoFerramenta.estado(contexto);
            if (estado != null) {
                estado.ticket(cotacao.getAtivo());
            }
            String resposta = String.format("%s: R$ %s\nHorário da cotação: %s (Brasília)\nFonte: %s. O preço pode estar atrasado.",
                    cotacao.getAtivo(), cotacao.getPreco().toPlainString().replace('.', ','),
                    DATA_BRASIL.format(cotacao.getData().toInstant()), cotacao.getFonte());
            if (!tickerAtual.equalsIgnoreCase(ticket.strip())) {
                resposta += "\nA Embraer passou a negociar na B3 como EMBJ3 em 03/11/2025; EMBR3 era o ticker anterior.";
            }
            return resposta;
        } catch (HttpClientErrorException.NotFound | ResourceNotFoundException exception) {
            if (TICKER.matcher(ticket.strip()).matches()) {
                return sugerirTickerAlternativo(ticket.strip(), contexto);
            }
            return sugerirComSeguranca(ticket, contexto);
        } catch (BadRequestException exception) {
            return exception.getMessage();
        } catch (HttpClientErrorException exception) {
            if (exception.getStatusCode().value() == 429) {
                return "A Brapi está com limite de consultas no momento. Tente novamente mais tarde.";
            }
            return "Não consegui consultar a Brapi. Verifique a configuração e o acesso à API.";
        } catch (RestClientException exception) {
            return "A Brapi está indisponível no momento. Tente novamente mais tarde.";
        }
    }

    private String tickerAtual(String ticket) {
        if (ticket != null && ticket.strip().equalsIgnoreCase("EMBR3")) {
            return "EMBJ3";
        }
        return ticket.strip().toUpperCase(Locale.ROOT);
    }

    private boolean contemTicker(String mensagem, String ticket) {
        return Pattern.compile("(?i)(?<![a-z0-9])" + Pattern.quote(ticket) + "(?![a-z0-9])")
                .matcher(mensagem).find();
    }

    private String sugerirComSeguranca(String termo, ToolContext contexto) {
        try {
            return sugerirAtivos(termo, contexto);
        } catch (RestClientException exception) {
            return "Não encontrei essa cotação e não consegui pesquisar o nome agora. Informe o ticker, como PETR4.";
        }
    }

    private String sugerirAtivos(String termo, ToolContext contexto) {
        String busca = termo.strip();
        String normalizado = normalizar(busca);
        if (normalizado.length() < 3) {
            return "Informe um nome de empresa ou ticker com pelo menos três caracteres.";
        }
        List<AtivoEncontradoDomain> encontrados = brapi.buscarAtivos(busca);
        var palavras = palavrasEmpresa(busca);
        if (encontrados.isEmpty() && !palavras.isEmpty() && !normalizado.equals(String.join(" ", palavras))) {
            encontrados = brapi.buscarAtivos(palavras.getFirst()).stream()
                    .filter(ativo -> palavras.stream().allMatch(palavra -> normalizar(ativo.nome()).contains(palavra))).toList();
        }
        if (encontrados.isEmpty() && normalizado.length() >= 5) {
            encontrados = brapi.buscarAtivos(normalizado.substring(0, 4)).stream()
                    .filter(ativo -> semelhante(normalizado, ativo))
                    .toList();
        }
        if (encontrados.isEmpty()) {
            return "Não encontrei um ativo para '" + busca + "'. Confira o nome ou informe o ticker, como PETR4.";
        }
        var tickers = encontrados.stream().map(AtivoEncontradoDomain::ticket).collect(Collectors.toSet());
        encontrados = encontrados.stream().filter(ativo -> !ativo.ticket().endsWith("F")
                || !tickers.contains(ativo.ticket().substring(0, ativo.ticket().length() - 1))).limit(5).toList();
        if (TICKER.matcher(busca).matches()) {
            String solicitado = busca.toUpperCase(Locale.ROOT);
            lembrar(contexto, encontrados, null, solicitado);
            return respostaTickerNaoEncontrado(solicitado, encontrados);
        }
        lembrar(contexto, encontrados, null);
        return formatarOpcoes(busca, encontrados);
    }

    private String sugerirTickerAlternativo(String ticket, ToolContext contexto) {
        try {
            List<AtivoEncontradoDomain> encontrados = brapi.buscarAtivos(ticket);
            List<AtivoEncontradoDomain> alternativas = encontrados.stream()
                    .filter(ativo -> !ativo.ticket().equalsIgnoreCase(ticket)).limit(5).toList();
            String solicitado = ticket.toUpperCase(Locale.ROOT);
            lembrar(contexto, alternativas, null, solicitado);
            return respostaTickerNaoEncontrado(solicitado, alternativas);
        } catch (RestClientException exception) {
            return "Não encontrei cotação para " + ticket.toUpperCase(Locale.ROOT)
                    + " e não consegui confirmar uma alternativa agora.";
        }
    }

    private String respostaTickerNaoEncontrado(String solicitado, List<AtivoEncontradoDomain> opcoes) {
        if (opcoes.size() == 1) {
            var alternativa = opcoes.getFirst();
            return "Não encontrei cotação para " + solicitado + ". A busca retornou "
                    + alternativa.ticket() + " — " + alternativa.nome()
                    + ". Posso consultar " + alternativa.ticket() + "?";
        }
        if (!opcoes.isEmpty()) {
            return "Não encontrei cotação para " + solicitado + ". Há outros ativos parecidos; "
                    + "informe o ticker exato se quiser consultar um deles.";
        }
        return "Não encontrei cotação para " + solicitado + ". Confira o ticker e tente novamente.";
    }

    private String formatarOpcoes(String busca, List<AtivoEncontradoDomain> encontrados) {
        String opcoes = encontrados.stream()
                .map(ativo -> ativo.ticket() + " — " + ativo.nome())
                .collect(Collectors.joining("\n"));
        return "Encontrei estas opções para '" + busca + "':\n" + opcoes
                + "\nInforme o ticker desejado para eu consultar a cotação.";
    }

    private boolean semelhante(String termo, AtivoEncontradoDomain ativo) {
        return Arrays.stream(normalizar(ativo.nome()).split("[^A-Z0-9]+"))
                .filter(palavra -> palavra.length() >= 4)
                .anyMatch(palavra -> distancia(termo, palavra) <= (termo.length() >= 8 ? 2 : 1));
    }

    private String normalizar(String valor) {
        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toUpperCase(Locale.ROOT);
    }

    private int distancia(String primeira, String segunda) {
        int[] anterior = new int[segunda.length() + 1];
        for (int j = 0; j <= segunda.length(); j++) {
            anterior[j] = j;
        }
        for (int i = 1; i <= primeira.length(); i++) {
            int[] atual = new int[segunda.length() + 1];
            atual[0] = i;
            for (int j = 1; j <= segunda.length(); j++) {
                atual[j] = Math.min(Math.min(atual[j - 1] + 1, anterior[j] + 1),
                        anterior[j - 1] + (primeira.charAt(i - 1) == segunda.charAt(j - 1) ? 0 : 1));
            }
            anterior = atual;
        }
        return anterior[segunda.length()];
    }

    public static Optional<String> nomeNaPergunta(String mensagem) {
        if (mensagem == null) {
            return Optional.empty();
        }
        var original = NOME_EMPRESA.matcher(mensagem);
        String nome;
        if (original.find()) {
            nome = original.group(1).strip();
        } else {
            var preco = PRECO_POR_NOME.matcher(mensagem.strip());
            if (!preco.matches()) {
                return Optional.empty();
            }
            nome = preco.group(1).strip();
        }
        nome = nome.replaceAll("[.!?]+$", "").strip();
        if (nome.length() > 32 || !nome.matches("[\\p{L}0-9.\\- ]+")
                || nome.toLowerCase(Locale.ROOT).matches(".*\\b(minha|meu|minhas|meus|carteira|carteiras|e)\\b.*")) {
            return Optional.empty();
        }
        return Optional.of(nome);
    }

    private record Sessao(List<AtivoEncontradoDomain> opcoes, String escolhido, String tickerSolicitado, long acesso) {
    }
}
