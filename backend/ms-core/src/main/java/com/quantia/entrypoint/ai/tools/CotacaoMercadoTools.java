package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.BrapiPort;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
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
    public String consultarComContexto(@ToolParam(description = "Ticker ou nome informado pela pessoa") String ativo,
                                       ToolContext contexto) {
        if (ativo == null || ativo.isBlank()) {
            return ResultadoFerramenta.faltantes(contexto, "consultarCotacao", "Informe o ticker ou nome da empresa.");
        }
        try {
            CotacaoDomain cotacao = useCase.consultarCotacao(ativo.strip());
            if (cotacao == null) {
                return pesquisar(ativo, contexto);
            }
            var estado = ResultadoFerramenta.estado(contexto);
            if (estado != null) {
                estado.ticket(cotacao.getAtivo());
            }
            return ResultadoFerramenta.sucesso(contexto, "consultarCotacao", formatar(cotacao));
        } catch (HttpClientErrorException.NotFound | ResourceNotFoundException exception) {
            return pesquisar(ativo, contexto);
        } catch (BadRequestException exception) {
            return ResultadoFerramenta.erro(contexto, "consultarCotacao", exception.getMessage());
        } catch (HttpClientErrorException exception) {
            String mensagem = exception.getStatusCode().value() == 429
                    ? "A Brapi está com limite de consultas. Tente novamente mais tarde."
                    : "Não consegui consultar a Brapi. Verifique a configuração e o acesso à API.";
            return ResultadoFerramenta.erro(contexto, "consultarCotacao", mensagem);
        } catch (RestClientException exception) {
            return ResultadoFerramenta.erro(contexto, "consultarCotacao",
                    "A Brapi está indisponível no momento. Tente novamente mais tarde.");
        }
    }

    public String consultar(String ativo) {
        return consultarComContexto(ativo, null);
    }

    private String pesquisar(String nome, ToolContext contexto) {
        try {
            List<AtivoEncontradoDomain> ativos = brapi.buscarAtivos(nome.strip());
            ativos = ativos.stream().filter(ativo -> !ativo.ticket().equalsIgnoreCase(nome.strip())).toList();
            if (ativos.isEmpty()) {
                return ResultadoFerramenta.erro(contexto, "consultarCotacao",
                        "Não encontrei cotação para " + nome + ". Confira o ticker ou nome e tente novamente.");
            }
            String opcoes = ativos.stream().limit(5).map(ativo -> ativo.ticket() + " — " + ativo.nome())
                    .collect(Collectors.joining("\n"));
            return ResultadoFerramenta.faltantes(contexto, "consultarCotacao",
                    "Encontrei estas opções:\n" + opcoes + "\nInforme o ticker desejado.");
        } catch (RestClientException exception) {
            return ResultadoFerramenta.erro(contexto, "consultarCotacao",
                    "Não consegui pesquisar esse ativo agora. Informe o ticker exato e tente novamente.");
        }
    }

    private String formatar(CotacaoDomain cotacao) {
        return "%s: R$ %s\nHorário da cotação: %s (Brasília)\nFonte: %s. O preço pode estar atrasado."
                .formatted(cotacao.getAtivo(), cotacao.getPreco().toPlainString().replace('.', ','),
                        DATA_BRASIL.format(cotacao.getData().toInstant()), cotacao.getFonte());
    }
}
