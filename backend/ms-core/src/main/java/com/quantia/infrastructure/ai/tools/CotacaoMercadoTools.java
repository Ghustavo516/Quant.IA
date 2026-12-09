package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.application.usecase.brapi.BrapiConsultaAtivoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.text.Normalizer;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

@Component
public class CotacaoMercadoTools {

    private static final DateTimeFormatter DATA_BRASIL = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")
            .withZone(ZoneId.of("America/Sao_Paulo"));
    private static final Pattern TICKER = Pattern.compile("(?i)^[a-z]{4}[0-9]{1,2}f?$");
    private static final Pattern NOME_EMPRESA = Pattern.compile(
            "(?iu)\\b(?:a[cç][aã]o|a[cç][oõ]es|empresa)\\s+(?:da|de|do)\\s+([\\p{L}0-9.-]+(?:\\s+(?!(?:hoje|agora|atualmente)\\b)[\\p{L}0-9.-]+){0,3})");
    private final CotacaoUseCase useCase;
    private final BrapiConsultaAtivoUseCase brapi;

    public CotacaoMercadoTools(CotacaoUseCase useCase, BrapiConsultaAtivoUseCase brapi) {
        this.useCase = useCase;
        this.brapi = brapi;
    }

    @Tool(name = "consultarCotacao", returnDirect = true, resultConverter = RespostaTextoConverter.class, description = "Consulta uma cotação na Brapi. Aceita nome ou ticker informado pelo usuário e pode sugerir ativos para confirmação. A cotação pode estar atrasada.")
    public String consultarComContexto(@ToolParam(description = "Nome ou ticker exatamente como informado pelo usuário; não invente nem corrija o código") String ticket,
                                       ToolContext contexto) {
        String mensagem = contexto != null && contexto.getContext().get("mensagemUsuario") instanceof String texto ? texto : "";
        if (ticket != null && TICKER.matcher(ticket.strip()).matches()
                && !contemTicker(mensagem, ticket.strip())) {
            var nome = NOME_EMPRESA.matcher(mensagem);
            if (!nome.find()) {
                return "Para confirmar a cotação, informe o nome da empresa ou o ticker exato, como PETR4.";
            }
            return consultar(nome.group(1).strip());
        }
        return consultar(ticket);
    }

    public String consultar(String ticket) {
        try {
            if (ticket == null || ticket.isBlank() || ticket.strip().length() > 32) {
                return "Informe o nome da empresa ou um ticker válido para consultar a cotação.";
            }
            if (ticket.strip().contains(" ")) {
                return sugerirAtivos(ticket);
            }
            var cotacao = useCase.consultaCotacao(ticket);
            return String.format("%s: R$ %s\nHorário da cotação: %s (Brasília)\nFonte: %s. O preço pode estar atrasado.",
                    cotacao.getAtivo(), cotacao.getPreco().toPlainString().replace('.', ','),
                    DATA_BRASIL.format(cotacao.getData().toInstant()), cotacao.getFonte());
        } catch (HttpClientErrorException.NotFound | ResourceNotFoundException exception) {
            return sugerirComSeguranca(ticket);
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

    private boolean contemTicker(String mensagem, String ticket) {
        return Pattern.compile("(?i)(?<![a-z0-9])" + Pattern.quote(ticket) + "(?![a-z0-9])")
                .matcher(mensagem).find();
    }

    private String sugerirComSeguranca(String termo) {
        try {
            return sugerirAtivos(termo);
        } catch (RestClientException exception) {
            return "Não encontrei essa cotação e não consegui pesquisar o nome agora. Informe o ticker, como PETR4.";
        }
    }

    private String sugerirAtivos(String termo) {
        String busca = termo.strip();
        String normalizado = normalizar(busca);
        if (normalizado.length() < 3) {
            return "Informe um nome de empresa ou ticker com pelo menos três caracteres.";
        }
        List<AtivoEncontradoDomain> encontrados = brapi.buscarAtivos(busca);
        if (encontrados.isEmpty() && normalizado.length() >= 5) {
            encontrados = brapi.buscarAtivos(normalizado.substring(0, 4)).stream()
                    .filter(ativo -> semelhante(normalizado, ativo))
                    .toList();
        }
        if (encontrados.isEmpty()) {
            return "Não encontrei um ativo para '" + busca + "'. Confira o nome ou informe o ticker, como PETR4.";
        }
        String opcoes = encontrados.stream().limit(5)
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
        for (int j = 0; j <= segunda.length(); j++) anterior[j] = j;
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
}
