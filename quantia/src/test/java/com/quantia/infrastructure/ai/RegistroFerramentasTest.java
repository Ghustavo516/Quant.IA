package com.quantia.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.quantia.application.model.EstadoConversa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

import java.util.Map;

class RegistroFerramentasTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "criarCarteira|Não crie uma carteira chamada Principal",
        "criarCarteira|Como eu crio uma carteira? Explique sem criar nada",
        "criarCarteira|Mostre um exemplo de criar carteira",
        "criarCarteira|Se eu pedir para criar uma carteira o que acontece?",
        "renomearMinhaCarteira|Não renomeie a carteira 9",
        "excluirMinhaCarteira|Explique como excluir minha carteira 9",
        "registrarLancamentoCarteira|Simule uma compra de 10 PETR4 por 35 reais",
        "registrarLancamentoCarteira|Não registre uma venda de 10 PETR4",
        "cadastrarAtivoMercado|Não cadastre PETR4 Petrobras ACAO",
        "criarAlertaPreco|Explique como criar alerta abaixo de 30",
        "cancelarMeuAlerta|Nunca cancele o alerta 10",
        "criarCarteira|Olá, tudo bem?",
        "criarCarteira|Quero saber mais sobre criptomoedas",
        "registrarLancamentoCarteira|Qual foi minha última compra de PETR4?",
        "registrarLancamentoCarteira|Vale a pena comprar PETR4?",
        "criarAlertaPreco|Qual meu alerta de PETR4?",
        "criarCarteira|Crie um alerta para PETR4 abaixo de 30",
        "cancelarMeuAlerta|Cancele minha compra de PETR4",
        "excluirMinhaCarteira|Exclua o alerta 9"
    })
    void bloqueiaMutacaoSemDelegarNemRegistrar(String nome, String mensagem) {
        var delegado = delegado(nome);
        var registro = new RegistroFerramentas();
        String resposta = RegistroFerramentas.verificar(delegado).call("{}", contexto(mensagem, registro));
        assertTrue(resposta.contains("não autoriza"), resposta);
        verify(delegado, never()).call(anyString(), any(ToolContext.class));
        assertFalse(registro.executou());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "criarCarteira|Crie uma carteira chamada Viagem",
        "criarCarteira|Quero criar uma carteira",
        "criarCarteira|Não compre ativos, crie uma carteira Principal",
        "renomearMinhaCarteira|Renomeie minha carteira 9 para Reserva",
        "excluirMinhaCarteira|Exclua minha carteira de ID 9",
        "registrarLancamentoCarteira|Comprei 10 PETR4 a 35 reais na carteira Principal",
        "registrarLancamentoCarteira|Registre a venda de 3 PETR4 a 40 reais",
        "cadastrarAtivoMercado|Cadastre PETR4 Petrobras como ACAO",
        "criarAlertaPreco|Avise quando PETR4 chegar a 40 reais",
        "criarAlertaPreco|Crie um alerta entre 30 e 40 reais",
        "cancelarMeuAlerta|Cancele meu alerta 10"
    })
    void pedidoPositivoDelegaERegistra(String nome, String mensagem) {
        var delegado = delegado(nome);
        var registro = new RegistroFerramentas();
        assertEquals("Executado", RegistroFerramentas.verificar(delegado).call("{}", contexto(mensagem, registro)));
        assertTrue(registro.executou());
    }

    @Test
    void continuacoesLegitimasUsamSomenteEstadoDaMensagemAtual() {
        var estadoNome = new EstadoConversa();
        estadoNome.aguardarNome();
        var nome = new RegistroFerramentas();
        var contextoNome = new ToolContext(Map.of("mensagemOriginal", "Reserva de emergência",
            "estadoConversa", estadoNome, "registroFerramentas", nome));
        assertEquals("Executado", RegistroFerramentas.verificar(delegado("criarCarteira")).call("{}", contextoNome));

        var estadoLancamento = new EstadoConversa();
        estadoLancamento.aguardarLancamento();
        var lancamento = new RegistroFerramentas();
        var contextoLancamento = new ToolContext(Map.of("mensagemOriginal", "Foram 10 a 35,50 na carteira Principal",
            "estadoConversa", estadoLancamento, "registroFerramentas", lancamento));
        assertEquals("Executado", RegistroFerramentas.verificar(delegado("registrarLancamentoCarteira"))
                .call("{}", contextoLancamento));
        assertTrue(nome.executou());
        assertTrue(lancamento.executou());
    }

    @Test
    void consultaSomenteLeituraNaoEhBloqueadaPorNegacao() {
        var registro = new RegistroFerramentas();
        assertEquals("Executado", RegistroFerramentas.verificar(delegado("listarMinhasCarteiras"))
                .call("{}", contexto("Não crie nada, apenas liste minhas carteiras", registro)));
        assertTrue(registro.executou());
    }

    @Test
    void falhaDoDelegadoNaoRegistraExecucaoBemSucedida() {
        var delegado = delegado("criarCarteira");
        when(delegado.call(anyString(), any(ToolContext.class))).thenThrow(new IllegalStateException("falha"));
        var registro = new RegistroFerramentas();
        assertThrows(IllegalStateException.class, () -> RegistroFerramentas.verificar(delegado)
                .call("{}", contexto("Crie uma carteira Principal", registro)));
        assertFalse(registro.executou());
    }

    @Test
    void evidenciaDeUmaMensagemNaoContaminaOutroUsuarioOuMensagem() {
        var usuarioA = new RegistroFerramentas();
        var usuarioB = new RegistroFerramentas();
        var callback = RegistroFerramentas.verificar(delegado("criarCarteira"));
        callback.call("{}", contexto("Crie uma carteira Principal", usuarioA));
        assertTrue(usuarioA.executou());
        assertFalse(usuarioB.executou());
        callback.call("{}", contexto("Não crie nada", usuarioB));
        assertFalse(usuarioB.executou());
    }

    @Test
    void preservaMetadadosEChamadasProgramaticasSemMensagemOriginal() {
        var delegado = delegado("criarCarteira");
        var callback = RegistroFerramentas.verificar(delegado);
        assertSame(delegado.getToolDefinition(), callback.getToolDefinition());
        assertSame(delegado.getToolMetadata(), callback.getToolMetadata());
        assertEquals("Executado", callback.call("{}", new ToolContext(Map.of())));
    }

    private ToolContext contexto(String mensagem, RegistroFerramentas registro) {
        return new ToolContext(Map.of("mensagemOriginal", mensagem, "registroFerramentas", registro));
    }

    private ToolCallback delegado(String nome) {
        var callback = mock(ToolCallback.class);
        when(callback.getToolDefinition()).thenReturn(ToolDefinition.builder().name(nome)
                .description("Ferramenta de teste").inputSchema("{}").build());
        when(callback.getToolMetadata()).thenReturn(ToolMetadata.builder().returnDirect(true).build());
        when(callback.call(anyString(), any(ToolContext.class))).thenReturn("Executado");
        return callback;
    }
}
