package com.quantia.infrastructure.notifications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.infrastructure.database.entities.NotificacaoAlertaEntity;
import com.quantia.infrastructure.database.enums.StatusNotificacaoEnum;
import com.quantia.infrastructure.database.repository.NotificacaoAlertaRepository;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.time.LocalDateTime;
import java.util.Optional;

class DespachanteNotificacoesTest {
    private final NotificacaoAlertaRepository repository = mock(NotificacaoAlertaRepository.class);

    private final MessageSenderPort sender = mock(MessageSenderPort.class);

    private final PlatformTransactionManager manager = mock(PlatformTransactionManager.class);

    private DespachanteNotificacoes despachante(int tentativas) {
        when(manager.getTransaction(any())).thenAnswer(i -> new SimpleTransactionStatus());
        return new DespachanteNotificacoes(repository, sender, manager, tentativas);
    }

    private NotificacaoAlertaEntity pendente() {
        var registro = new NotificacaoAlertaEntity();
        registro.setId(1L);
        registro.setChatId(10L);
        registro.setMensagem("Alerta PETR4");
        registro.setDisponivelEm(LocalDateTime.now().minusSeconds(1));
        when(repository.bloquear(1L)).thenReturn(Optional.of(registro));
        return registro;
    }

    @Test
    void envioConcluidoNaoSeRepete() {
        var despachante = despachante(5);
        var registro = pendente();
        despachante.enviar(1L);
        despachante.enviar(1L);
        assertEquals(StatusNotificacaoEnum.ENVIADA, registro.getStatus());
        assertEquals(1, registro.getTentativas());
        verify(sender).sendMessage(10L, "Alerta PETR4");
    }

    @Test
    void falhasRespeitamBackoffELimiteDeTentativas() {
        var despachante = despachante(2);
        var registro = pendente();
        doThrow(new IllegalStateException("detalhe que não deve ser persistido"))
                .when(sender)
                .sendMessage(anyLong(), anyString());
        despachante.enviar(1L);
        assertEquals(StatusNotificacaoEnum.PENDENTE, registro.getStatus());
        assertTrue(registro.getDisponivelEm().isAfter(LocalDateTime.now()));
        assertEquals("IllegalStateException", registro.getUltimaFalha());
        despachante.enviar(1L);
        verify(sender, times(1)).sendMessage(anyLong(), anyString());
        registro.setDisponivelEm(LocalDateTime.now().minusSeconds(1));
        despachante.enviar(1L);
        assertEquals(StatusNotificacaoEnum.FALHOU, registro.getStatus());
        assertEquals(2, registro.getTentativas());
        despachante.enviar(1L);
        verify(sender, times(2)).sendMessage(anyLong(), anyString());
    }

    @Test
    void reservaDeProcessoEncerradoExpiraSemBloqueioPermanente() {
        var despachante = despachante(5);
        var registro = pendente();
        registro.setStatus(StatusNotificacaoEnum.EM_ENVIO);
        registro.setTentativas(1);
        registro.setDisponivelEm(LocalDateTime.now().plusMinutes(1));
        despachante.enviar(1L);
        verifyNoInteractions(sender);
        registro.setDisponivelEm(LocalDateTime.now().minusSeconds(1));
        despachante.enviar(1L);
        assertEquals(StatusNotificacaoEnum.ENVIADA, registro.getStatus());
        assertEquals(2, registro.getTentativas());
    }
}
