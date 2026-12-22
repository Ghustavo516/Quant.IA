package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.BrapiPort;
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
import java.util.stream.Collectors;

@Component
public class CotacaoMercadoTools {

    private static final DateTimeFormatter DATA_BRASIL = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")
            .withZone(ZoneId.of("America/Sao_Paulo"));

    private final CotacaoMercadoUseCase useCase;

    private final BrapiPort brapi;

    public CotacaoMercadoTools(CotacaoMercadoUseCase useCase, BrapiPort brapi) {
        this.useCase = useCase;
        this.brapi = brapi;
    }

    @Tool(name = "consultarCotacao", returnDirect = true, resultConverter = RespostaTextoConverter.class,
            description = "Consulta a cotação do ticker informado. Se receber um nome, pesquisa os tickers disponíveis.")
    public String consultarComContexto(@ToolParam(description = "Ticker ou nome informado pela pessoa") String ticket,
                                       ToolContext contexto) {
        if (ticket == null || ticket.isBlank()) {
            return "Informe o ticker ou nome da empresa.";
        }
        String termo = ticket.strip();
        if (termo.codePoints().anyMatch(Character::isWhitespace)) {
            return pesquisar(termo);
        }
        try {
            CotacaoDomain cotacao = useCase.consultarCotacao(termo);
            var estado = ContextoFerramenta.estado(contexto);
            if (estado != null) {
                estado.ticket(cotacao.getAtivo());
            }
            return formatar(cotacao);
        } catch (HttpClientErrorException.NotFound | ResourceNotFoundException exception) {
            return pesquisar(termo);
        } catch (BadRequestException exception) {
            return exception.getMessage();
        } catch (HttpClientErrorException exception) {
            String mensagem = exception.getStatusCode().value() == 429
                    ? "A Brapi está com limite de consultas. Tente novamente mais tarde."
                    : "Não consegui consultar a Brapi. Verifique a configuração e o acesso à API.";
            return mensagem;
        } catch (RestClientException exception) {
            return "A Brapi está indisponível no momento. Tente novamente mais tarde.";
        }
    }

    private String pesquisar(String nome) {
        try {
            List<AtivoEncontradoDomain> ativos = brapi.buscarAtivos(nome);
            ativos = ativos.stream().filter(ativo -> !ativo.ticket().equalsIgnoreCase(nome)).toList();
            if (ativos.isEmpty()) {
                return "Não encontrei cotação para " + nome + ". Confira o ticker ou nome e tente novamente.";
            }
            String opcoes = ativos.stream().limit(5).map(ativo -> ativo.ticket() + " — " + ativo.nome())
                    .collect(Collectors.joining("\n"));
            return "Encontrei estas opções:\n" + opcoes + "\nInforme o ticker desejado.";
        } catch (RestClientException exception) {
            return "Não consegui pesquisar esse ativo agora. Informe o ticker exato e tente novamente.";
        }
    }

    private String formatar(CotacaoDomain cotacao) {
        return "%s: R$ %s\nHorário da cotação: %s (Brasília)\nFonte: %s. O preço pode estar atrasado."
                .formatted(cotacao.getAtivo(), cotacao.getPreco().toPlainString().replace('.', ','),
                        DATA_BRASIL.format(cotacao.getData().toInstant()), cotacao.getFonte());
    }
}
