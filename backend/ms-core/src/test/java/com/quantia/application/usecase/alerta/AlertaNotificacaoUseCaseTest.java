package com.quantia.application.usecase.alerta;

import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.entities.CotacaoMercadoEntity;
import com.quantia.infrastructure.database.entities.UsuarioTelegramEntity;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;
import com.quantia.infrastructure.database.repository.CotacaoMercadoRepository;
import com.quantia.infrastructure.database.repository.UsuarioTelegramRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AlertaNotificacaoUseCaseTest {

    private final AlertaUsuarioRepository alertas = mock(AlertaUsuarioRepository.class);
    private final CotacaoMercadoRepository cotacoes = mock(CotacaoMercadoRepository.class);
    private final UsuarioTelegramRepository usuarios = mock(UsuarioTelegramRepository.class);
    private final MessageSenderPort sender = mock(MessageSenderPort.class);
    private final AlertaNotificacaoUseCase useCase =
            new AlertaNotificacaoUseCase(alertas, cotacoes, usuarios, sender, 15);

    @Test
    void disparaUmaVezQuandoPrecoAtingeAlvo() {
        AlertaUsuarioEntity alerta = alerta();
        CotacaoMercadoEntity cotacao = cotacao("40.00", LocalDateTime.now());
        UsuarioTelegramEntity usuario = new UsuarioTelegramEntity();
        usuario.setIdConversaTelegram(55L);
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(cotacoes.findFirstByAtivoIdOrderByDataDescIdDesc(2L)).thenReturn(Optional.of(cotacao));
        when(usuarios.buscarParaAlteracao(3L)).thenReturn(Optional.of(usuario));

        useCase.verificar(1L);
        useCase.verificar(1L);

        assertEquals(StatusAlertaEnum.DISPARADO, alerta.getStatus());
        verify(sender, times(1)).sendMessage(eq(55L), contains("PETR4"));
    }

    @Test
    void naoDisparaComCotacaoAntigaOuAbaixoDoAlvo() {
        AlertaUsuarioEntity alerta = alerta();
        when(alertas.buscarParaAlteracao(1L)).thenReturn(Optional.of(alerta));
        when(cotacoes.findFirstByAtivoIdOrderByDataDescIdDesc(2L))
                .thenReturn(Optional.of(cotacao("50", LocalDateTime.now().minusMinutes(16))))
                .thenReturn(Optional.of(cotacao("39", LocalDateTime.now())));
        useCase.verificar(1L);
        useCase.verificar(1L);
        assertEquals(StatusAlertaEnum.ATIVO, alerta.getStatus());
        verifyNoInteractions(sender);
    }

    private AlertaUsuarioEntity alerta() {
        AtivoMercadoEntity ativo = new AtivoMercadoEntity();
        ativo.setId(2L);
        ativo.setCodigo("PETR4");
        AlertaUsuarioEntity alerta = new AlertaUsuarioEntity();
        alerta.setIdUsuario(3L);
        alerta.setAtivo(ativo);
        alerta.setCondicao(TipoCondicaoAlertaEnum.MAIOR_IGUAL);
        alerta.setPrecoAlvo(new BigDecimal("40"));
        alerta.setStatus(StatusAlertaEnum.ATIVO);
        return alerta;
    }

    private CotacaoMercadoEntity cotacao(String preco, LocalDateTime data) {
        CotacaoMercadoEntity cotacao = new CotacaoMercadoEntity();
        cotacao.setPreco(new BigDecimal(preco));
        cotacao.setData(data);
        return cotacao;
    }
}
