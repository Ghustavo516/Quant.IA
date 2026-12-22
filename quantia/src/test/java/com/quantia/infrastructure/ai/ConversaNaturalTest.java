package com.quantia.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.quantia.application.enums.PendenciaConversaEnum;
import com.quantia.application.model.EstadoConversa;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.CarteiraPosicoesDomain;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.infrastructure.database.repository.OperacaoExecutadaRepository;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;

import io.micrometer.observation.ObservationRegistry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

class ConversaNaturalTest {

    private final OperacoesIdempotentes operacoes =
            new OperacoesIdempotentes(
                    mock(OperacaoExecutadaRepository.class),
                    mock(PlatformTransactionManager.class));

    private final CarteiraUsuarioUseCase useCase = mock(CarteiraUsuarioUseCase.class);

    private final CarteiraUsuarioTools carteiras = new CarteiraUsuarioTools(useCase, operacoes);

    @Test
    void respostaDoModeloPreservaHistoricoAnterior() {
        var modelo = mock(ChatModel.class);
        when(modelo.getOptions()).thenReturn(ChatOptions.builder().build());
        when(modelo.call(any(Prompt.class)))
                .thenReturn(
                        new ChatResponse(
                                List.of(
                                        new Generation(
                                                new AssistantMessage(
                                                        "Vamos organizar sua carteira.")))));
        var sessoes = new SessoesConversa(200, 30, 12, 8000);
        var sessao = sessoes.obter("telegram:2:usuario:1");
        sessao.registrar("Estou organizando minha aposentadoria", "Vamos organizar.");
        var adapter = new SpringAiConversationAdapter(ChatClient.builder(modelo).build(), sessoes);

        assertEquals(
                "Vamos organizar sua carteira.",
                adapter.conversation(1L, 2L, "Como posso organizar meus investimentos?"));

        var captor = ArgumentCaptor.forClass(Prompt.class);
        verify(modelo).call(captor.capture());
        assertTrue(
                captor.getValue().getInstructions().stream()
                        .anyMatch(
                                m -> "Estou organizando minha aposentadoria".equals(m.getText())));
        assertEquals("Vamos organizar sua carteira.", sessao.historico().getLast().getText());
    }

    @Test
    void listaCarteirasEmUmaUnicaChamadaAoModelo() {
        var modelo = mock(ChatModel.class);
        when(modelo.getOptions()).thenReturn(OllamaChatOptions.builder().build());
        var chamada = new AssistantMessage.ToolCall("1", "function", "listarMinhasCarteiras", "{}");
        var mensagem = AssistantMessage.builder().toolCalls(List.of(chamada)).build();
        when(modelo.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(new Generation(mensagem))));
        var carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Principal");
        when(useCase.listarResumo(1L)).thenReturn(List.of(carteira));

        var cliente =
                ChatClient.builder(modelo)
                        .defaultToolCallbacks(ToolCallbacks.from(carteiras))
                        .build();
        var adapter =
                new SpringAiConversationAdapter(cliente, new SessoesConversa(200, 30, 12, 8000));

        assertEquals(
                "Suas carteiras:\n9: Principal",
                adapter.conversation(1L, 2L, "Quais são minhas carteiras?"));
        verify(modelo).call(any(Prompt.class));
    }

    @Test
    void consultaPosicoesEmUmaUnicaChamadaAoModelo() {
        var modelo = mock(ChatModel.class);
        when(modelo.getOptions()).thenReturn(OllamaChatOptions.builder().build());
        var chamada =
                new AssistantMessage.ToolCall(
                        "1", "function", "consultarMinhaCarteira", "{\"carteiraId\":9}");
        var mensagem = AssistantMessage.builder().toolCalls(List.of(chamada)).build();
        when(modelo.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(new Generation(mensagem))));
        when(useCase.consultarPosicoes(1L, 9L))
                .thenReturn(new CarteiraPosicoesDomain(9L, "Principal", List.of()));
        var cliente =
                ChatClient.builder(modelo)
                        .defaultToolCallbacks(ToolCallbacks.from(carteiras))
                        .build();
        var adapter =
                new SpringAiConversationAdapter(cliente, new SessoesConversa(200, 30, 12, 8000));

        assertEquals(
                "A carteira Principal ainda não tem posições.",
                adapter.conversation(1L, 2L, "Qual a posição da carteira de ID 9?"));
        verify(modelo).call(any(Prompt.class));
        verify(useCase).consultarPosicoes(1L, 9L);
    }

    @Test
    void limiteDoSpringAiPreservaResultadoDaEtapaExecutada() {
        var modelo = mock(ChatModel.class);
        when(modelo.getOptions()).thenReturn(OllamaChatOptions.builder().build());
        var chamadas =
                List.of(
                        new AssistantMessage.ToolCall(
                                "1", "function", "criarCarteira", "{\"nome\":\"Principal\"}"),
                        new AssistantMessage.ToolCall(
                                "2", "function", "criarCarteira", "{\"nome\":\"Viagem\"}"));
        when(modelo.call(any(Prompt.class)))
                .thenReturn(
                        new ChatResponse(
                                List.of(
                                        new Generation(
                                                AssistantMessage.builder()
                                                        .toolCalls(chamadas)
                                                        .build()))));
        var carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Principal");
        when(useCase.criar(1L, "Principal")).thenReturn(carteira);

        var gerenciador = ToolCallingManager.builder().maxTotalToolCalls(1).build();
        var cliente =
                ChatClient.builder(
                                modelo,
                                ObservationRegistry.NOOP,
                                null,
                                null,
                                ToolCallingAdvisor.builder().toolCallingManager(gerenciador))
                        .defaultToolCallbacks(ToolCallbacks.from(carteiras))
                        .build();
        var adapter =
                new SpringAiConversationAdapter(cliente, new SessoesConversa(200, 30, 12, 8000));
        String resposta = adapter.conversation(1L, 2L, "Crie as carteiras Principal e Viagem.");

        assertTrue(resposta.contains("Carteira Principal criada com ID 9."), resposta);
        assertTrue(resposta.contains("Parei esta tarefa"), resposta);
        verify(useCase, never()).criar(1L, "Viagem");
        verify(modelo).call(any(Prompt.class));
    }

    @Test
    void compraEmEtapasResolveNomeCarteiraEPreservaDataInformada() {
        var estado = new EstadoConversa();
        var contexto = new ToolContext(Map.of("usuarioId", 1L, "estadoConversa", estado));
        String pergunta =
                carteiras.registrar(
                        null, null, "PETR4", TipoOperacaoEnum.ENTRADA, 10, null, "ontem", contexto);
        assertTrue(pergunta.contains("preço por unidade"));
        assertEquals(PendenciaConversaEnum.LANCAMENTO, estado.pendente());
        verifyNoInteractions(useCase);
        var carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Principal");
        when(useCase.listarResumo(1L)).thenReturn(List.of(carteira));
        String resposta =
                carteiras.registrar(
                        null,
                        "Principal",
                        null,
                        null,
                        null,
                        new BigDecimal("35.50"),
                        null,
                        contexto);
        assertTrue(resposta.contains("registrado"));
        verify(useCase)
                .registrarLancamento(
                        1L,
                        9L,
                        "PETR4",
                        TipoOperacaoEnum.ENTRADA,
                        10,
                        new BigDecimal("35.50"),
                        LocalDate.now().minusDays(1).atStartOfDay());
        assertEquals(PendenciaConversaEnum.NENHUMA, estado.pendente());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void ausenciaDeDataNaoDescartaDadosDaCompraPendente(String data) {
        var estado = new EstadoConversa();
        var contexto = new ToolContext(Map.of("usuarioId", 1L, "estadoConversa", estado));
        String resposta =
                carteiras.registrar(
                        null, null, "PETR4", TipoOperacaoEnum.ENTRADA, null, null, data, contexto);
        assertTrue(resposta.contains("quantidade"), resposta);
        assertEquals("PETR4", estado.ticket());
        assertEquals(TipoOperacaoEnum.ENTRADA, estado.tipo());
        verifyNoInteractions(useCase);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-12-09T13:30:00Z", "2026-12-09T10:30:00-03:00"})
    void aceitaDataIsoComOffsetPreservandoInstante(String data) {
        var contexto = new ToolContext(Map.of("usuarioId", 1L));
        String resposta =
                carteiras.registrar(
                        9L,
                        null,
                        "PETR4",
                        TipoOperacaoEnum.ENTRADA,
                        10,
                        BigDecimal.TEN,
                        data,
                        contexto);
        assertTrue(resposta.contains("registrado"), resposta);
        var captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(useCase)
                .registrarLancamento(
                        eq(1L),
                        eq(9L),
                        eq("PETR4"),
                        eq(TipoOperacaoEnum.ENTRADA),
                        eq(10),
                        eq(BigDecimal.TEN),
                        captor.capture());
        assertEquals(
                OffsetDateTime.parse(data)
                        .atZoneSameInstant(ZoneId.systemDefault())
                        .toLocalDateTime(),
                captor.getValue());
    }

    @Test
    void carteiraDeNomeAmbiguoNaoExecutaLancamento() {
        var primeira = new CarteiraDomain();
        primeira.setId(1L);
        primeira.setNome("Principal");
        var segunda = new CarteiraDomain();
        segunda.setId(2L);
        segunda.setNome("Principal");
        when(useCase.listarResumo(1L)).thenReturn(List.of(primeira, segunda));
        String resposta =
                carteiras.registrar(
                        null,
                        "Principal",
                        "PETR4",
                        TipoOperacaoEnum.ENTRADA,
                        10,
                        BigDecimal.TEN,
                        null,
                        new ToolContext(Map.of("usuarioId", 1L)));
        assertTrue(resposta.contains("mais de uma"));
        verify(useCase, never())
                .registrarLancamento(any(), any(), any(), any(), any(), any(), any());
    }
}
