package com.quantia.application.usecase.alerta;

import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.application.usecase.alerta.implementation.AlertaNotificacaoUseCaseImpl;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.application.gateway.UsuarioGateway;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.UsuarioDomain;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AlertaDomainNotificacaoUseCaseTest {

    private final AlertaUsuarioGateway alertas = mock(AlertaUsuarioGateway.class);
    private final CotacaoMercadoGateway cotacoes = mock(CotacaoMercadoGateway.class);
    private final UsuarioGateway usuarios = mock(UsuarioGateway.class);
    private final MessageSenderPort sender = mock(MessageSenderPort.class);
    private final AlertaNotificacaoUseCaseImpl useCase =
            new AlertaNotificacaoUseCaseImpl(alertas, cotacoes, usuarios, sender, 15);

    @Test
    void disparaUmaVezQuandoPrecoAtingeAlvo() {
        AlertaDomain alerta = alerta();
        CotacaoDomain cotacao = cotacao("40.00", LocalDateTime.now());
        UsuarioDomain usuario = new UsuarioDomain();
        usuario.setIdConversaTelegram(55L);
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(cotacoes.consultarUltimaPorAtivo(2L)).thenReturn(Optional.of(cotacao));
        when(usuarios.buscarParaAlteracao(3L)).thenReturn(Optional.of(usuario));

        doAnswer(invocation -> { alerta.setStatus(StatusAlertaEnum.DISPARADO); return null; })
                .when(alertas).marcarDisparado(1L);
        useCase.verificar(1L);
        useCase.verificar(1L);

        assertEquals(StatusAlertaEnum.DISPARADO, alerta.getStatus());
        verify(alertas).marcarDisparado(1L);
        verify(sender, times(1)).sendMessage(eq(55L), contains("PETR4"));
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
        verifyNoInteractions(sender);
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
