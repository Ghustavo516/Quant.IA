package com.quantia.infrastructure.ai;

import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ConversaNaturalTest {

    private final CarteiraUsuarioUseCase useCase = mock(CarteiraUsuarioUseCase.class);

    private final CarteiraUsuarioTools carteiras = new CarteiraUsuarioTools(useCase);



    @Test
    void respostaDoModeloPreservaHistoricoAnterior() {
        var modelo = mock(ChatModel.class);
        when(modelo.getOptions()).thenReturn(ChatOptions.builder().build());
        when(modelo.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("Vamos organizar sua carteira.")))));
        var memoria = MessageWindowChatMemory.builder().maxMessages(12).build();
        memoria.add("telegram:2:usuario:1", List.of(new UserMessage("Estou organizando minha aposentadoria"),
                new AssistantMessage("Vamos organizar.")));
        var cliente = ChatClient.builder(modelo).defaultAdvisors(MessageChatMemoryAdvisor.builder(memoria).build()).build();
        var adapter = new SpringAiConversationAdapter(cliente, memoria, List.of(), new SessoesConversa(200, 30));
        assertEquals("Vamos organizar sua carteira.", adapter.conversation(1L, 2L, "Como posso organizar meus investimentos?"));
        assertTrue(memoria.get("telegram:2:usuario:1").stream()
                .anyMatch(m -> "Estou organizando minha aposentadoria".equals(m.getText())));
        assertTrue(memoria.get("telegram:2:usuario:1").stream()
                .anyMatch(m -> "Vamos organizar sua carteira.".equals(m.getText())));
    }

    @Test
    void compraEmEtapasResolveNomeCarteiraEPreservaDataInformada() {
        var estado = new EstadoConversa();
        var registro = new RegistroFerramentas();
        var contexto = new ToolContext(Map.of("usuarioId", 1L, "estadoConversa", estado, "registroFerramentas", registro));
        String pergunta = carteiras.registrar(null, null, "PETR4", TipoOperacaoEnum.ENTRADA,
                10, null, "ontem", contexto);
        assertTrue(pergunta.contains("preço por unidade"));
        assertEquals(EstadoConversa.Pendente.LANCAMENTO, estado.pendente());
        verifyNoInteractions(useCase);
        var carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Principal");
        when(useCase.listarResumo(1L)).thenReturn(List.of(carteira));
        String resposta = carteiras.registrar(null, "Principal", null, null, null,
                new BigDecimal("35.50"), null, contexto);
        assertTrue(resposta.contains("registrado"));
        verify(useCase).registrarLancamento(1L, 9L, "PETR4", TipoOperacaoEnum.ENTRADA, 10,
                new BigDecimal("35.50"), LocalDate.now().minusDays(1).atStartOfDay());
        assertEquals(EstadoConversa.Pendente.NENHUMA, estado.pendente());
        assertEquals(ResultadoFerramenta.Status.DADOS_FALTANTES, registro.resultados().getFirst().status());
        assertEquals(ResultadoFerramenta.Status.SUCESSO, registro.resultados().getLast().status());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void ausenciaDeDataNaoDescartaDadosDaCompraPendente(String data) {
        var estado = new EstadoConversa();
        var contexto = new ToolContext(Map.of("usuarioId", 1L, "estadoConversa", estado));
        String resposta = carteiras.registrar(null, null, "PETR4", TipoOperacaoEnum.ENTRADA,
                null, null, data, contexto);
        assertTrue(resposta.contains("quantidade"), resposta);
        assertEquals("PETR4", estado.ticket());
        assertEquals(TipoOperacaoEnum.ENTRADA, estado.tipo());
        verifyNoInteractions(useCase);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-12-09T13:30:00Z", "2026-12-09T10:30:00-03:00"})
    void aceitaDataIsoComOffsetPreservandoInstante(String data) {
        var contexto = new ToolContext(Map.of("usuarioId", 1L));
        String resposta = carteiras.registrar(9L, null, "PETR4", TipoOperacaoEnum.ENTRADA,
                10, BigDecimal.TEN, data, contexto);
        assertTrue(resposta.contains("registrado"), resposta);
        var captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(useCase).registrarLancamento(eq(1L), eq(9L), eq("PETR4"), eq(TipoOperacaoEnum.ENTRADA),
                eq(10), eq(BigDecimal.TEN), captor.capture());
        assertEquals(OffsetDateTime.parse(data).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime(), captor.getValue());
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
        String resposta = carteiras.registrar(null, "Principal", "PETR4", TipoOperacaoEnum.ENTRADA,
                10, BigDecimal.TEN, null, new ToolContext(Map.of("usuarioId", 1L)));
        assertTrue(resposta.contains("mais de uma"));
        verify(useCase, never()).registrarLancamento(any(), any(), any(), any(), any(), any(), any());
    }
}
