package com.quantia.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.quantia.application.model.EstadoConversa;
import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import com.quantia.entrypoint.ai.tools.AtivoMercadoTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.model.ToolContext;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

class RecuperacaoFerramentasTest {

    private static final String LEITURA = "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{}}";
    private static final String CADASTRO = """
        {"name":"cadastrarAtivoMercado","arguments":{"ticket":"PETR4","nome":"Petrobras","tipo":"ACAO"}}
        """;

    private final AtivoMercadoUseCase ativos = mock(AtivoMercadoUseCase.class);
    private final CarteiraUsuarioUseCase carteiras = mock(CarteiraUsuarioUseCase.class);
    private final AlertaUsuarioUseCase alertas = mock(AlertaUsuarioUseCase.class);
    private final CotacaoMercadoUseCase cotacoes = mock(CotacaoMercadoUseCase.class);
    private final MercadoPort mercado = mock(MercadoPort.class);
    private final OperacoesIdempotentesPort operacoes = mock(OperacoesIdempotentesPort.class);
    private final RegistroFerramentas registro = new RegistroFerramentas();
    private final EstadoConversa estado = new EstadoConversa();
    // Desativa a checagem global: o parser de recuperação deve impô-la explicitamente.
    private final ObjectMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();
    private final RecuperacaoFerramentas recuperacao = new RecuperacaoFerramentas(mapper,
        new AtivoMercadoTools(ativos, operacoes), new CarteiraUsuarioTools(carteiras, operacoes),
        new AlertaUsuarioTools(alertas, operacoes), new CotacaoMercadoTools(cotacoes, mercado));

    @ParameterizedTest
    @ValueSource(strings = {"json", "codefence", "tool_call"})
    void recuperaLeituraApenasDoEnvelopeCompletoERegistraExecucaoReal(String formato) {
        String envelope = switch (formato) {
            case "codefence" -> "```json\n" + LEITURA + "\n```";
            case "tool_call" -> "<tool_call>" + LEITURA + "</tool_call>";
            default -> LEITURA;
        };
        when(carteiras.listarResumo(17L)).thenReturn(List.of());
        assertEquals("Você ainda não possui carteiras.", recuperacao.recuperar(envelope,
            contexto("Liste minhas carteiras")).orElseThrow());
        assertTrue(registro.executou());
        verify(carteiras).listarResumo(17L);
        verifyNoInteractions(ativos, alertas, cotacoes, mercado, operacoes);
    }

    @Test
    void recuperaCadastroSolicitadoExplicitamentePreservandoConferenciaDeArgumentos() {
        when(operacoes.executar(anyString(), any())).thenAnswer(chamada -> {
            Supplier<String> acao = chamada.getArgument(1);
            return acao.get();
        });
        when(ativos.cadastrar(any())).thenAnswer(chamada -> chamada.getArgument(0));
        String resposta = recuperacao.recuperar(CADASTRO,
            contexto("Cadastre PETR4 com nome Petrobras e tipo ACAO.")).orElseThrow();
        assertEquals("Ativo cadastrado: PETR4 - Petrobras", resposta);
        assertTrue(registro.executou());
        verify(ativos).cadastrar(argThat(ativo -> "PETR4".equals(ativo.getTicket())
                && "Petrobras".equals(ativo.getNome()) && ativo.getTipo() == TipoVariavelEnum.ACAO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Qual o valor de PETR4?", "Olá!", "Não cadastre PETR4 com nome Petrobras e tipo ACAO.",
        "Explique como cadastrar PETR4 com nome Petrobras e tipo ACAO sem cadastrar.",
        "Se eu cadastrar PETR4 com nome Petrobras e tipo ACAO, o que acontece?"})
    void envelopeDeMutacaoNaoTransformaPerguntaNegacaoOuHipoteseEmAutorizacao(String original) {
        String resposta = recuperacao.recuperar(CADASTRO, contexto(original)).orElseThrow();
        assertTrue(resposta.contains("não autoriza"), resposta);
        assertFalse(registro.executou());
        verifyNoInteractions(ativos, carteiras, alertas, cotacoes, mercado, operacoes);
    }

    @Test
    void pedidoDeCadastroNaoAutorizaArgumentosInventadosPeloModelo() {
        String resposta = recuperacao.recuperar(CADASTRO,
            contexto("Cadastre VALE3 com nome Vale e tipo ACAO.")).orElseThrow();
        assertFalse(resposta.contains("Ativo cadastrado"), resposta);
        verifyNoInteractions(ativos, operacoes);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ok", "{", "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{", "[]",
        "[{\"name\":\"listarMinhasCarteiras\",\"arguments\":{}}]",
        "{\"name\":\"listarMinhasCarteiras\"}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":null}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":[]}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":\"{}\"}",
        "{\"name\":17,\"arguments\":{}}",
        "{\"name\":\"ferramentaInexistente\",\"arguments\":{}}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{},\"extra\":true}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{\"usuarioId\":99}}",
        "{\"name\":\"criarCarteira\",\"arguments\":{\"nome\":{\"valor\":\"Fraude\"}}}",
        "{\"name\":\"cadastrarAtivoMercado\",\"arguments\":{\"ticket\":\"PETR4\",\"nome\":\"Petrobras\",\"tipo\":\"INVALIDO\"}}",
        "Vou executar {\"name\":\"listarMinhasCarteiras\",\"arguments\":{}}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{}} seguido de texto",
        "```\n{\"name\":\"listarMinhasCarteiras\",\"arguments\":{}}\n```",
        "<tool_call>{\"name\":\"listarMinhasCarteiras\",\"arguments\":{}}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{}} {}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{},\"name\":\"criarCarteira\"}",
        "{\"name\":\"listarMinhasCarteiras\",\"arguments\":{},\"arguments\":{\"nome\":\"Fraude\"}}"})
    void desconhecidoMalformadoIncompletoOuComCamposExtrasNuncaExecuta(String resposta) {
        assertTrue(recuperacao.recuperar(resposta, contexto("Crie uma carteira chamada Fraude.")).isEmpty());
        assertFalse(registro.executou());
        verifyNoInteractions(ativos, carteiras, alertas, cotacoes, mercado, operacoes);
    }

    @Test
    void naoRecuperaSemProvenienciaDoPedidoOuSemRegistroDeExecucao() {
        assertTrue(recuperacao.recuperar(null, contexto("Liste minhas carteiras")).isEmpty());
        assertTrue(recuperacao.recuperar(CADASTRO, null).isEmpty());
        assertTrue(recuperacao.recuperar(CADASTRO, new ToolContext(Map.of("usuarioId", 17L))).isEmpty());
        assertTrue(recuperacao.recuperar(CADASTRO, new ToolContext(Map.of("mensagemOriginal", " ",
            "registroFerramentas", registro))).isEmpty());
        assertTrue(recuperacao.recuperar(CADASTRO, new ToolContext(Map.of("mensagemOriginal",
            "Cadastre PETR4 com nome Petrobras e tipo ACAO.", "usuarioId", 17L))).isEmpty());
        assertFalse(registro.executou());
        verifyNoInteractions(ativos, carteiras, alertas, cotacoes, mercado, operacoes);
    }

    @Test
    void envelopeGrandeDemaisNaoExecuta() {
        String resposta = "{\"name\":\"criarCarteira\",\"arguments\":{\"nome\":\"" + "x".repeat(8000) + "\"}}";
        assertTrue(recuperacao.recuperar(resposta, contexto("Crie uma carteira")).isEmpty());
        verifyNoInteractions(carteiras, operacoes);
        assertFalse(registro.executou());
    }

    private ToolContext contexto(String original) {
        return new ToolContext(Map.of("usuarioId", 17L, "estadoConversa", estado,
            "mensagemOriginal", original, "registroFerramentas", registro));
    }
}
