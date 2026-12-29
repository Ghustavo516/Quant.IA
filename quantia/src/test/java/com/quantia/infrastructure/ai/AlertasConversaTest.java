package com.quantia.infrastructure.ai;

import com.quantia.application.model.EstadoConversa;
import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AlertasConversaTest {
    private final AlertaUsuarioUseCase useCase = mock(AlertaUsuarioUseCase.class);
    private final OperacoesIdempotentesPort operacoes = mock(OperacoesIdempotentesPort.class);
    private final AlertaUsuarioTools ferramentas = new AlertaUsuarioTools(useCase, operacoes);
    private final AlertasConversa conversa = new AlertasConversa(ferramentas, new ObjectMapper());
    private final EstadoConversa estado = new EstadoConversa();
    private final RegistroFerramentas registro = new RegistroFerramentas();

    @BeforeEach
    @SuppressWarnings("unchecked")
    void executarSomenteAcaoVerificada() {
        when(operacoes.executar(anyString(), any())).thenAnswer(i -> ((Supplier<String>) i.getArgument(1)).get());
    }

    @Test
    void criaFaixaComPapéisOriginaisPelaFerramentaVerificada() {
        var alerta = new AlertaDomain();
        alerta.setId(3L);
        when(useCase.criar(1L, "TOTS3", TipoCondicaoAlertaEnum.ENTRE, new BigDecimal("30"), new BigDecimal("40"), "BRL"))
                .thenReturn(alerta);
        String original = "Crie um alerta de preço para TOTS3 quando estiver entre R$ 30 e R$ 40, incluindo os limites.";
        var resposta = conversa.responder(original, estado, contexto(original));
        assertTrue(resposta.orElseThrow().contains("Alerta 3"));
        assertTrue(registro.executou());
        verify(useCase).criar(1L, "TOTS3", TipoCondicaoAlertaEnum.ENTRE, new BigDecimal("30"), new BigDecimal("40"), "BRL");
    }

    @Test
    void preservaExatoEMoedaUsdSemModelo() {
        var alerta = new AlertaDomain();
        alerta.setId(4L);
        alerta.setMoeda("USD");
        when(useCase.criar(1L, "GOOGL", TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "USD")).thenReturn(alerta);
        String original = "Crie alerta para GOOGL quando atingir 200 dólares americanos.";
        assertTrue(conversa.responder(original, estado, contexto(original)).orElseThrow().contains("USD IGUAL 200"));
        verify(useCase).criar(1L, "GOOGL", TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "USD");
    }

    @Test
    void usaAtivoSelecionadoParaComparador() {
        estado.ticketMercado("TOTS3");
        var alerta = new AlertaDomain();
        alerta.setId(5L);
        when(useCase.criar(1L, "TOTS3", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("31.41"), null, "BRL")).thenReturn(alerta);
        String original = "Me avise quando ela estiver no mínimo R$ 31,41.";
        assertTrue(conversa.responder(original, estado, contexto(original)).isPresent());
        verify(useCase).criar(1L, "TOTS3", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("31.41"), null, "BRL");
    }

    @Test
    void dadosParciaisNaoCriamAlerta() {
        String original = "Crie alerta TOTS3 por faixa, mínimo R$ 30. Ainda não informei máximo.";
        assertTrue(conversa.responder(original, estado, contexto(original)).isPresent());
        verifyNoInteractions(useCase);
        verify(operacoes, never()).executar(anyString(), any());
    }

    @Test
    void listaECancelaIdExplicito() {
        when(useCase.listar(1L)).thenReturn(List.of());
        String lista = "Liste meus alertas";
        assertEquals("Você ainda não possui alertas.", conversa.responder(lista, estado, contexto(lista)).orElseThrow());
        String cancelamento = "Cancele meu alerta de ID 7";
        assertEquals("Alerta cancelado.", conversa.responder(cancelamento, estado, contexto(cancelamento)).orElseThrow());
        verify(useCase).cancelar(1L, 7L);
    }

    @Test
    void negacaoEConceitoFicamParaConversaSemEfeitoColateral() {
        for (String original : List.of("Não crie alerta TOTS3 acima de R$ 30", "Explique como criar alerta TOTS3 acima de R$ 30")) {
            assertTrue(conversa.responder(original, estado, contexto(original)).isEmpty());
        }
        verifyNoInteractions(useCase);
        verify(operacoes, never()).executar(anyString(), any());
    }

    private ToolContext contexto(String original) {
        return new ToolContext(Map.of("usuarioId", 1L, "estadoConversa", estado,
            "mensagemOriginal", original, "registroFerramentas", registro));
    }
}
