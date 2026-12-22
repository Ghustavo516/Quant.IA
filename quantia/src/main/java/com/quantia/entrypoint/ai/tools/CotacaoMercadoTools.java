package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class CotacaoMercadoTools {

    private static final DateTimeFormatter DATA_BRASIL =
            DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")
                    .withZone(ZoneId.of("America/Sao_Paulo"));
    private static final Pattern TICKER_B3 = Pattern.compile("[A-Z]{4}[0-9]{1,2}F?");

    private final CotacaoMercadoUseCase useCase;

    private final MercadoPort brapi;

    public CotacaoMercadoTools(CotacaoMercadoUseCase useCase, MercadoPort brapi) {
        this.useCase = useCase;
        this.brapi = brapi;
    }

    @Tool(
            name = "consultarCotacao",
            returnDirect = true,
            resultConverter = RespostaTextoConverter.class,
            description =
                    "Consulta a última cotação por nome da empresa ou ticker. Resolve nomes pela"
                        + " Brapi. Omita nomeOuTicker para continuar com o ativo selecionado. Não"
                        + " confirma fechamento diário.")
    public String consultarComContexto(
            @ToolParam(
                            required = false,
                            description =
                                    "Somente nome da empresa ou ticker, sem preço, fechou ou hoje")
                    String nomeOuTicker,
            ToolContext contexto) {
        var estado = ContextoFerramenta.estado(contexto);
        String termo = nomeOuTicker;
        if (termo == null || termo.isBlank()) {
            termo = estado == null ? null : estado.ticket();
        }
        if (termo == null || termo.isBlank()) {
            return "Informe o ticker ou nome da empresa.";
        }
        termo = termo.strip();
        try {
            String codigo = termo.toUpperCase(Locale.ROOT);
            if (TICKER_B3.matcher(codigo).matches()) {
                try {
                    return cotar(codigo, contexto);
                } catch (HttpClientErrorException.NotFound | ResourceNotFoundException exception) {
                    return pesquisar(termo, contexto, codigo);
                }
            }
            return pesquisar(termo, contexto, null);
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        } catch (HttpClientErrorException.NotFound exception) {
            return "O ativo foi identificado, mas sua cotação está indisponível na Brapi.";
        } catch (HttpClientErrorException exception) {
            return exception.getStatusCode().value() == 429
                    ? "A Brapi está com limite de consultas. Tente novamente mais tarde."
                    : "Não consegui consultar a Brapi. Verifique a configuração e o acesso à API.";
        } catch (RestClientException exception) {
            return "A Brapi está indisponível no momento. Tente novamente mais tarde.";
        }
    }

    private String cotar(String codigo, ToolContext contexto) {
        CotacaoDomain cotacao = useCase.consultarCotacao(codigo);
        var estado = ContextoFerramenta.estado(contexto);
        if (estado != null) {
            estado.ticket(cotacao.getAtivo());
        }
        return formatar(cotacao);
    }

    private String pesquisar(String nome, ToolContext contexto, String indisponivel) {
        List<AtivoEncontradoDomain> encontrados = brapi.buscarAtivos(nome);
        var codigos =
                encontrados.stream().map(AtivoEncontradoDomain::ticket).collect(Collectors.toSet());
        var ativos =
                encontrados.stream()
                        .filter(ativo -> !ativo.ticket().equalsIgnoreCase(indisponivel))
                        .filter(
                                ativo -> {
                                    String ticket = ativo.ticket();
                                    return !ticket.endsWith("F")
                                            || !codigos.contains(
                                                    ticket.substring(0, ticket.length() - 1));
                                })
                        .distinct()
                        .toList();
        var estado = ContextoFerramenta.estado(contexto);
        if (estado != null) {
            estado.opcoesAtivos(ativos);
        }
        if (ativos.isEmpty()) {
            return "Não encontrei cotação para "
                    + nome
                    + ". Confira o ticker ou nome e tente novamente.";
        }
        if (ativos.size() == 1) {
            var ativo = ativos.getFirst();
            return ativo.nome() + " (" + ativo.ticket() + ")\n" + cotar(ativo.ticket(), contexto);
        }
        String opcoes =
                ativos.stream()
                        .limit(5)
                        .map(ativo -> ativo.ticket() + " — " + ativo.nome())
                        .collect(Collectors.joining("\n"));
        return "Encontrei estas opções:\n" + opcoes + "\nInforme o ticker desejado.";
    }

    private String formatar(CotacaoDomain cotacao) {
        return ("%s: R$ %s\n"
                        + "Horário da última cotação: %s (Brasília)\n"
                        + "Fonte: %s. O preço pode estar atrasado. O fechamento diário não foi"
                        + " confirmado.")
                .formatted(
                        cotacao.getAtivo(),
                        cotacao.getPreco().toPlainString().replace('.', ','),
                        DATA_BRASIL.format(cotacao.getData().toInstant()),
                        cotacao.getFonte());
    }
}
