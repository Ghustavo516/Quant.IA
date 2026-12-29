package com.quantia.entrypoint.ai.tools;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.enums.TipoVariavelEnum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.model.ToolContext;

import java.util.Map;
import java.util.function.Supplier;

class CadastroAtivoSeguroTest {

    private final AtivoMercadoUseCase useCase = mock(AtivoMercadoUseCase.class);
    private final OperacoesIdempotentesPort operacoes = mock(OperacoesIdempotentesPort.class);
    private final AtivoMercadoTools tools = new AtivoMercadoTools(useCase, operacoes);

    @ParameterizedTest
    @ValueSource(strings = {"Cadastre a Petrobras", "Cadastre PETR4 com nome Petrobras",
        "Cadastre uma ação da Petrobras", "Cadastre PETR4 como ação", "Cadastre PETR4F Petrobras ACAO",
        "Cadastre PETR4.SA Petrobras ACAO"})
    void dadosAusentesOuTickerDiferenteNaoAutorizamCadastro(String mensagem) {
        String resposta = tools.cadastrar("PETR4", "Petrobras", TipoVariavelEnum.ACAO, contexto(mensagem));
        assertTrue(resposta.contains("informe explicitamente"), resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Não cadastre PETR4 Petrobras ACAO", "Explique como cadastrar PETR4 Petrobras ACAO",
        "Sem cadastrar PETR4 Petrobras ACAO", "PETR4 Petrobras ACAO", "Nunca cadastre PETR4 Petrobras ACAO"})
    void negacaoOuExplicacaoNaoAutorizamGravacao(String mensagem) {
        String resposta = tools.cadastrar("PETR4", "Petrobras", TipoVariavelEnum.ACAO, contexto(mensagem));
        assertTrue(resposta.contains("Nenhum ativo foi cadastrado"), resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void cadastroCompletoPreservaNomeComAcentosETipoExpressoPorPalavra() {
        prepararGravacao();
        String resposta = tools.cadastrar("ITUB4", "Itaú", TipoVariavelEnum.ACAO,
            contexto("cadastre itub4 com nome ITAU como uma ação."));
        assertEquals("Ativo cadastrado: ITUB4 - Itaú", resposta);
        verify(useCase).cadastrar(argThat(ativo -> ativo.getTicket().equals("ITUB4")
                && ativo.getNome().equals("Itaú") && ativo.getTipo() == TipoVariavelEnum.ACAO));
    }

    @Test
    void nomeNaoEhInferidoApenasAPartirDoTicker() {
        String resposta = tools.cadastrar("VALE3", "Vale", TipoVariavelEnum.ACAO,
            contexto("Cadastre VALE3 como ACAO"));
        assertTrue(resposta.contains("informe explicitamente"), resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void contextoProgramaticoSemMensagemMantemContratoExistente() {
        prepararGravacao();
        assertEquals("Ativo cadastrado: PETR4 - Petrobras", tools.cadastrar("PETR4", "Petrobras",
            TipoVariavelEnum.ACAO, new ToolContext(Map.of("usuarioId", 42L))));
    }

    private ToolContext contexto(String mensagem) {
        return new ToolContext(Map.of("usuarioId", 42L, "mensagemOriginal", mensagem));
    }

    private void prepararGravacao() {
        when(useCase.cadastrar(any())).thenAnswer(i -> i.getArgument(0));
        when(operacoes.executar(anyString(), any())).thenAnswer(i -> {
            Supplier<String> acao = i.getArgument(1);
            return acao.get();
        });
    }
}
