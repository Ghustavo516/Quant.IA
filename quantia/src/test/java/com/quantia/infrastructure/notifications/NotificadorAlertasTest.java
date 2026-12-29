package com.quantia.infrastructure.notifications;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quantia.application.usecase.alerta.AlertaNotificacaoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

class NotificadorAlertasTest {
    private final AlertaUsuarioRepository repository = mock(AlertaUsuarioRepository.class);

    private final AlertaNotificacaoUseCase alertas = mock(AlertaNotificacaoUseCase.class);

    private final CotacaoMercadoUseCase cotacoes = mock(CotacaoMercadoUseCase.class);

    private final NotificadorAlertas notificador =
            new NotificadorAlertas(repository, alertas, cotacoes, true, 900, Clock.systemUTC());

    @Test
    void falhaRepetidaAguardaAntesDeConsultarNovamente() {
        var instante = new AtomicReference<>(Instant.parse("2026-01-01T00:00:00Z"));
        var clock = new Clock() {
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            public Clock withZone(ZoneId zona) {
                return this;
            }

            public Instant instant() {
                return instante.get();
            }
        };
        var comEspera = new NotificadorAlertas(repository, alertas, cotacoes, true, 900, clock);
        when(repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO))
                .thenReturn(Collections.singletonList(new Object[]{1L, "PETR4"}));
        when(cotacoes.consultarCotacao("PETR4")).thenThrow(new IllegalStateException());
        comEspera.verificar();
        comEspera.verificar();
        verify(cotacoes, times(1)).consultarCotacao("PETR4");
        instante.set(instante.get().plusSeconds(61));
        comEspera.verificar();
        verify(cotacoes, times(2)).consultarCotacao("PETR4");
        instante.set(instante.get().plusSeconds(61));
        comEspera.verificar();
        verify(cotacoes, times(2)).consultarCotacao("PETR4");
    }

    @Test
    void coletaUmaVezPorAtivoEVerificaTodosOsAlertas() {
        when(repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO))
                .thenReturn(List.of(new Object[]{1L, "PETR4"}, new Object[]{2L, "PETR4"}));
        when(cotacoes.consultarCotacao("PETR4"))
                .thenReturn(new CotacaoDomain("PETR4", new BigDecimal("40"), Date.from(Instant.now()), "BRAPI"));

        notificador.verificar();

        verify(cotacoes, times(1)).consultarCotacao("PETR4");
        verify(cotacoes, times(1)).registrar(eq("PETR4"), eq(new BigDecimal("40")), any(), eq("BRAPI"));
        verify(alertas).verificar(eq(1L), any(CotacaoDomain.class));
        verify(alertas).verificar(eq(2L), any(CotacaoDomain.class));
    }

    @Test
    void coletaEstrangeiraPreservaMoedaEFonteNoHistorico() {
        when(repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO))
                .thenReturn(Collections.singletonList(new Object[]{1L, "GOOGL"}));
        var cotacao = new CotacaoDomain("GOOGL", new BigDecimal("200"), Date.from(Instant.now()), "Yahoo Finance");
        cotacao.setMoeda("USD");
        when(cotacoes.consultarCotacao("GOOGL")).thenReturn(cotacao);
        notificador.verificar();
        verify(cotacoes).registrarComMoeda(eq("GOOGL"), eq(new BigDecimal("200")), any(), eq("Yahoo Finance"), eq("USD"));
        verify(cotacoes, never()).registrar(any(), any(), any(), any());
        verify(alertas).verificar(1L, cotacao);
    }

    @Test
    void falhaDaBrapiNaoDisparaAlertaComCotacaoAntigaNemImpedeOutrosAtivos() {
        when(repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO))
                .thenReturn(List.of(new Object[]{1L, "PETR4"}, new Object[]{2L, "PETR4"}, new Object[]{3L, "VALE3"}));
        when(cotacoes.consultarCotacao("PETR4")).thenThrow(new IllegalStateException());
        when(cotacoes.consultarCotacao("VALE3"))
                .thenReturn(new CotacaoDomain("VALE3", new BigDecimal("60"), Date.from(Instant.now()), "BRAPI"));

        notificador.verificar();

        verify(cotacoes, times(1)).consultarCotacao("PETR4");
        verify(alertas, never()).verificar(eq(1L), any());
        verify(alertas, never()).verificar(eq(2L), any());
        verify(alertas).verificar(eq(3L), any(CotacaoDomain.class));
    }
}
