package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.brapi.BrapiConsultaAtivoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.infrastructure.ai.ConsultasDiretas;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.model.ToolContext;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConversaCotacaoTest {
    private final CotacaoUseCase cotacoes = mock(CotacaoUseCase.class);

    private final BrapiConsultaAtivoUseCase brapi = mock(BrapiConsultaAtivoUseCase.class);

    private final CotacaoMercadoTools ferramenta = new CotacaoMercadoTools(cotacoes, brapi);

    private ToolContext contexto(String id, String texto) {
        return new ToolContext(Map.of("conversationId", id, "mensagemUsuario", texto));
    }

    private List<AtivoEncontradoDomain> itau() {
        return List.of(new AtivoEncontradoDomain("ITUB4", "ITAU UNIBANCO HOLDING S.A."),
                new AtivoEncontradoDomain("ITUB3", "ITAU UNIBANCO HOLDING S.A."),
                new AtivoEncontradoDomain("ITUB4F", "ITAU UNIBANCO HOLDING S.A."),
                new AtivoEncontradoDomain("ITSA4", "ITAUSA S.A."));
    }

    @Test
    void nomeDaEmpresaEscolhaDaAcaoEPerguntaDeAcompanhamento() {
        when(brapi.buscarAtivos("itau")).thenReturn(itau());
        String inicial = ferramenta.consultarComContexto("itau", contexto("a", "qual o valor da acao do itau"));
        assertTrue(inicial.contains("ITUB4"));
        assertFalse(inicial.contains("ITUB4F"));
        var ctx = contexto("a", "itau unibanco");
        String escolha = ferramenta.continuar("itau unibanco", ctx).orElseThrow();
        assertTrue(escolha.contains("ITUB3"));
        assertTrue(escolha.contains("ITUB4"));
        assertFalse(escolha.contains("ITSA4"));
        assertTrue(ferramenta.continuar("qual o preço?", ctx).orElseThrow().contains("ticker"));
        verifyNoInteractions(cotacoes);
        when(cotacoes.consultaCotacao("ITUB4")).thenReturn(new CotacaoDomain("ITUB4", new BigDecimal("35.50"), new Date(), "BRAPI"));
        assertTrue(ferramenta.continuar("ITUB4", ctx).orElseThrow().contains("R$ 35,50"));
        assertTrue(ferramenta.continuar("qual o preço ?", ctx).orElseThrow().contains("Fonte: BRAPI"));
        verify(cotacoes, times(2)).consultaCotacao("ITUB4");
        assertTrue(ferramenta.continuar("qual o preço?", contexto("b", "")).isEmpty());
    }

    @Test
    void itauBancoPesquisaNomeReordenadoSemInventarTicker() {
        when(brapi.buscarAtivos("itau banco")).thenReturn(List.of());
        when(brapi.buscarAtivos("ITAU")).thenReturn(itau());
        String resposta = ferramenta.consultarComContexto("itau banco", contexto("a", "qual o preco da acao do itau banco"));
        assertTrue(resposta.contains("ITUB4"));
        verifyNoInteractions(cotacoes);
    }

    @Test
    void entendeClasseDaAcaoECancelamento() {
        when(brapi.buscarAtivos("itau")).thenReturn(itau());
        var ctx = contexto("a", "qual o valor de itau");
        ferramenta.consultarComContexto("itau", ctx);
        when(cotacoes.consultaCotacao("ITUB4")).thenReturn(new CotacaoDomain("ITUB4", BigDecimal.TEN, new Date(), "BRAPI"));
        assertTrue(ferramenta.continuar("a preferencial", ctx).orElseThrow().contains("ticker"));
        ferramenta.continuar("itau unibanco", ctx).orElseThrow();
        assertTrue(ferramenta.continuar("a preferencial", ctx).orElseThrow().contains("R$ 10"));
        assertTrue(ferramenta.continuar("e quanto ta custando?", ctx).orElseThrow().contains("R$ 10"));
        assertTrue(ferramenta.continuar("cancelar", ctx).orElseThrow().contains("cancelada"));
        assertTrue(ferramenta.continuar("qual o preço?", ctx).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"qual o preço?", "e o valor agora?", "qual a cotação?", "quanto custa?", "quanto vale hoje?", "quanto está?", "e quanto tá custando?", "qual o preço dela?"})
    void reconhecePerguntasNaturaisDeAcompanhamento(String pergunta) {
        assertTrue(CotacaoMercadoTools.perguntaDeAcompanhamento(pergunta));
        assertFalse(CotacaoMercadoTools.perguntaDeAcompanhamento("qual o preço do Bradesco?"));
    }

    @Test
    void classeEscolhidaPermaneceFiltradaAoInformarEmpresa() {
        when(brapi.buscarAtivos("itau")).thenReturn(itau());
        var ctx = contexto("classe", "qual o valor de itau");
        ferramenta.consultarComContexto("itau", ctx);
        String preferenciais = ferramenta.continuar("preferencial", ctx).orElseThrow();
        assertTrue(preferenciais.contains("ITUB4"));
        assertTrue(preferenciais.contains("ITSA4"));
        assertFalse(preferenciais.contains("ITUB3"));
        when(cotacoes.consultaCotacao("ITUB4")).thenReturn(new CotacaoDomain("ITUB4", BigDecimal.TEN, new Date(), "BRAPI"));
        assertTrue(ferramenta.continuar("itau unibanco", ctx).orElseThrow().contains("R$ 10"));
        verify(cotacoes).consultaCotacao("ITUB4");
    }

    @Test
    void tickerComPontoFinalConsultaCotacaoSemPesquisarNome() {
        var ctx = contexto("ticker", "qual o preço da ação de PETR4.");
        when(cotacoes.consultaCotacao("PETR4")).thenReturn(new CotacaoDomain("PETR4", BigDecimal.TEN, new Date(), "BRAPI"));
        assertTrue(ferramenta.consultarComContexto("PETR4", ctx).contains("R$ 10"));
        verifyNoInteractions(brapi);
    }

    @Test
    void mudancaDeAssuntoNaoUsaPrecoAnterior() {
        when(brapi.buscarAtivos("itau")).thenReturn(itau());
        ferramenta.consultarComContexto("itau", contexto("a", "qual o valor de itau"));
        assertTrue(ferramenta.continuar("crie uma carteira chamada itau", contexto("a", "")).isEmpty());
        when(brapi.buscarAtivos("zzzz")).thenReturn(List.of());
        ferramenta.consultarComContexto("zzzz", contexto("a", "qual o valor de zzzz"));
        assertTrue(ferramenta.continuar("qual o preço?", contexto("a", "")).isEmpty());
    }

    @Test
    void tickerAntigoDaEmbraerConsultaCodigoAtualEExplicaAMudanca() {
        var contexto = contexto("embraer", "EMBR3 fechou hoje");
        when(cotacoes.consultaCotacao("EMBJ3"))
                .thenReturn(new CotacaoDomain("EMBJ3", new BigDecimal("65.25"), new java.util.Date(), "BRAPI"));

        String resposta = ferramenta.consultarComContexto("EMBR3", contexto);
        assertTrue(resposta.contains("EMBJ3: R$ 65,25"));
        assertTrue(resposta.contains("ticker anterior"));
        verify(cotacoes).consultaCotacao("EMBJ3");
        verifyNoInteractions(brapi);
    }

    @Test
    void perguntaDiretaSobreFechamentoComTickerVaiParaConsultaSemModelo() {
        when(cotacoes.consultaCotacao("EMBJ3"))
                .thenReturn(new CotacaoDomain("EMBJ3", new BigDecimal("65.25"), new java.util.Date(), "BRAPI"));
        var consultasDiretas = new ConsultasDiretas(
                mock(CarteiraUsuarioTools.class),
                mock(AlertaUsuarioTools.class),
                ferramenta);

        String resposta = consultasDiretas.executar(1L, "EMBR3 fechou hoje", "chat:1").orElseThrow();

        assertTrue(resposta.contains("EMBJ3: R$ 65,25"));
        verify(cotacoes).consultaCotacao("EMBJ3");
    }

    @Test
    void pedidoDeAlertaComTickerEPrecoNaoViraConsultaDeCotacao() {
        var consultasDiretas = new ConsultasDiretas(
                mock(CarteiraUsuarioTools.class), mock(AlertaUsuarioTools.class), ferramenta);

        assertTrue(consultasDiretas.executar(1L,
                "Crie um alerta para TEST5 quando o preço for maior ou igual a R$ 40,00.", "chat:1").isEmpty());
        verifyNoInteractions(cotacoes, brapi);
    }

    @Test
    void cancelamentoExplicitoDeAlertaVaiDiretoAoServico() {
        var alertas = mock(AlertaUsuarioTools.class);
        when(alertas.cancelar(eq(7L), any())).thenReturn("Alerta cancelado.");
        var consultasDiretas = new ConsultasDiretas(mock(CarteiraUsuarioTools.class), alertas, ferramenta);

        assertEquals("Alerta cancelado.",
                consultasDiretas.executar(1L, "Cancele meu alerta de ID 7.", "chat:1").orElseThrow());
        verify(alertas).cancelar(eq(7L), any());
        verifyNoInteractions(cotacoes, brapi);
    }

    @Test
    void cotacaoEmUmaUnicaOpcaoRetornaPrecoNoAcompanhamento() {
        var contexto = contexto("embraer", "qual o preço da ação da Embraer?");
        when(brapi.buscarAtivos("Embraer"))
                .thenReturn(List.of(new AtivoEncontradoDomain("EMBJ3", "EMBRAER S.A.")));
        when(cotacoes.consultaCotacao("EMBJ3"))
                .thenReturn(new CotacaoDomain("EMBJ3", new BigDecimal("65.25"), new java.util.Date(), "BRAPI"));

        assertTrue(ferramenta.consultarComContexto("Embraer", contexto).contains("ticker"));
        assertTrue(ferramenta.continuar("qual o preço?", contexto).orElseThrow().contains("R$ 65,25"));
        verify(cotacoes).consultaCotacao("EMBJ3");
    }
}
