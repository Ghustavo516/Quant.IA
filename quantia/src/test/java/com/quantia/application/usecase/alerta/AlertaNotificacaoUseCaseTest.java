package com.quantia.application.usecase.alerta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.application.gateway.NotificacaoAlertaGateway;
import com.quantia.application.gateway.UsuarioGateway;
import com.quantia.application.usecase.alerta.implementation.AlertaNotificacaoUseCaseImpl;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.UsuarioDomain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

class AlertaNotificacaoUseCaseTest {

    private final AlertaUsuarioGateway alertas = mock(AlertaUsuarioGateway.class);

    private final CotacaoMercadoGateway cotacoes = mock(CotacaoMercadoGateway.class);

    private final UsuarioGateway usuarios = mock(UsuarioGateway.class);

    private final NotificacaoAlertaGateway notificacoes = mock(NotificacaoAlertaGateway.class);

    private final AlertaNotificacaoUseCaseImpl useCase =
            new AlertaNotificacaoUseCaseImpl(alertas, cotacoes, usuarios, notificacoes, 15);

    @Test
    void disparaUmaVezQuandoPrecoAtingeAlvo() {
        AlertaDomain alerta = alerta();
        CotacaoDomain cotacao = cotacao("40.00", LocalDateTime.now());
        UsuarioDomain usuario = new UsuarioDomain();
        usuario.setIdConversaTelegram(55L);
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(cotacoes.consultarUltimaPorAtivo(2L)).thenReturn(Optional.of(cotacao));
        when(usuarios.buscarPorId(3L)).thenReturn(Optional.of(usuario));

        doAnswer(invocation -> {
            alerta.setStatus(StatusAlertaEnum.DISPARADO);
            return null;
        }).when(alertas).marcarDisparado(1L);

        useCase.verificar(1L);
        useCase.verificar(1L);

        assertEquals(StatusAlertaEnum.DISPARADO, alerta.getStatus());
        verify(alertas).marcarDisparado(1L);
        verify(notificacoes, times(1)).enfileirar(eq(1L), eq(55L), contains("PETR4"));
    }

    @Test
    void naoDisparaComCotacaoAntigaOuAbaixoDoAlvo() {
        AlertaDomain alerta = alerta();
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(cotacoes.consultarUltimaPorAtivo(2L))
                .thenReturn(Optional.of(cotacao("50", LocalDateTime.now().minusMinutes(16))))
                .thenReturn(Optional.of(cotacao("39", LocalDateTime.now())));
        useCase.verificar(1L);
        useCase.verificar(1L);
        assertEquals(StatusAlertaEnum.ATIVO, alerta.getStatus());
        verifyNoInteractions(notificacoes);
    }

    @ParameterizedTest
    @CsvSource({"MAIOR,39,false", "MAIOR,40,false", "MAIOR,41,true", "MAIOR_IGUAL,39,false", "MAIOR_IGUAL,40,true",
        "MAIOR_IGUAL,41,true", "MENOR,39,true", "MENOR,40,false", "MENOR,41,false", "MENOR_IGUAL,39,true",
        "MENOR_IGUAL,40,true", "MENOR_IGUAL,41,false", "IGUAL,39,false", "IGUAL,40,true", "IGUAL,41,false"})
    void avaliaTodasAsCondicoes(TipoCondicaoAlertaEnum condicao, String preco, boolean dispara) {
        var alerta = alerta();
        alerta.setCondicao(condicao);
        var usuario = new UsuarioDomain();
        usuario.setIdConversaTelegram(55L);
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(cotacoes.consultarUltimaPorAtivo(2L)).thenReturn(Optional.of(cotacao(preco, LocalDateTime.now())));
        when(usuarios.buscarPorId(3L)).thenReturn(Optional.of(usuario));
        useCase.verificar(1L);
        verify(notificacoes, times(dispara ? 1 : 0)).enfileirar(eq(1L), eq(55L), anyString());
        verify(alertas, times(dispara ? 1 : 0)).marcarDisparado(1L);
    }

    @Test
    void falhaAoEnfileirarNaoMarcaAlertaComoDisparado() {
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta()));
        when(cotacoes.consultarUltimaPorAtivo(2L)).thenReturn(Optional.of(cotacao("40", LocalDateTime.now())));
        var usuario = new UsuarioDomain();
        usuario.setIdConversaTelegram(55L);
        when(usuarios.buscarPorId(3L)).thenReturn(Optional.of(usuario));
        doThrow(new IllegalStateException()).when(notificacoes).enfileirar(anyLong(), anyLong(), anyString());
        assertThrows(IllegalStateException.class, () -> useCase.verificar(1L));
        verify(alertas, never()).marcarDisparado(anyLong());
    }

    @Test
    void ignoraCotacaoFuturaOuDeOutroAtivo() {
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta()));
        var futura = cotacao("40", LocalDateTime.now().plusMinutes(5));
        futura.setAtivo("PETR4");
        useCase.verificar(1L, futura);
        var outro = cotacao("40", LocalDateTime.now());
        outro.setAtivo("VALE3");
        useCase.verificar(1L, outro);
        verifyNoInteractions(notificacoes);
    }

    @ParameterizedTest
    @CsvSource({"29.99,false", "30,true", "35,true", "40,true", "40.01,false"})
    void faixaIncluiAmbosOsLimitesSemDispararFora(String preco, boolean dispara) {
        var alerta = alerta();
        alerta.setCondicao(TipoCondicaoAlertaEnum.ENTRE);
        alerta.setPrecoAlvo(new BigDecimal("30"));
        alerta.setPrecoMaximo(new BigDecimal("40"));
        var usuario = new UsuarioDomain();
        usuario.setIdConversaTelegram(55L);
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(cotacoes.consultarUltimaPorAtivo(2L)).thenReturn(Optional.of(cotacao(preco, LocalDateTime.now())));
        when(usuarios.buscarPorId(3L)).thenReturn(Optional.of(usuario));
        useCase.verificar(1L);
        verify(notificacoes, times(dispara ? 1 : 0)).enfileirar(eq(1L), eq(55L), contains("faixa inclusiva"));
    }

    @ParameterizedTest
    @CsvSource({"-1", "0", "30.00001", "9999999999999999"})
    void precoInvalidoNaoDisparaAlertaMenor(String preco) {
        var alerta = alerta();
        alerta.setCondicao(TipoCondicaoAlertaEnum.MENOR);
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        var cotacao = cotacao(preco, LocalDateTime.now());
        cotacao.setAtivo("PETR4");
        useCase.verificar(1L, cotacao);
        verifyNoInteractions(notificacoes);
    }

    @Test
    void moedaDiferenteNaoDisparaENotificacaoEmUsdMantemFonte() {
        var alerta = alerta();
        alerta.setMoeda("USD");
        var usuario = new UsuarioDomain();
        usuario.setIdConversaTelegram(55L);
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(usuarios.buscarPorId(3L)).thenReturn(Optional.of(usuario));
        var cotacao = cotacao("40", LocalDateTime.now());
        cotacao.setAtivo("PETR4");
        cotacao.setFonte("Yahoo Finance");
        useCase.verificar(1L, cotacao);
        verifyNoInteractions(notificacoes);
        cotacao.setMoeda("USD");
        useCase.verificar(1L, cotacao);
        verify(notificacoes).enfileirar(eq(1L), eq(55L), contains("USD 40"));
        verify(notificacoes).enfileirar(eq(1L), eq(55L), contains("Yahoo Finance"));
    }

    private AlertaDomain alerta() {
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setId(2L);
        ativo.setTicket("PETR4");
        AlertaDomain alerta = new AlertaDomain();
        alerta.setIdUsuario(3L);
        alerta.setAtivo(ativo);
        alerta.setCondicao(TipoCondicaoAlertaEnum.MAIOR_IGUAL);
        alerta.setPrecoAlvo(new BigDecimal("40"));
        alerta.setStatus(StatusAlertaEnum.ATIVO);
        return alerta;
    }

    private CotacaoDomain cotacao(String preco, LocalDateTime data) {
        CotacaoDomain cotacao = new CotacaoDomain();
        cotacao.setPreco(new BigDecimal(preco));
        cotacao.setData(Date.from(data.atZone(ZoneId.systemDefault()).toInstant()));
        return cotacao;
    }
}
