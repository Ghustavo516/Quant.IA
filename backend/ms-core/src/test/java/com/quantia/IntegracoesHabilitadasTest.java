package com.quantia;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.application.usecase.usuario.TelegramVinculoUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.model.AtivoVariavel;
import com.quantia.infrastructure.ai.NotificadorAlertas;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:integracoes;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
        "jwt.secret=a-test-secret-with-at-least-32-bytes",
        "telegram.enabled=true", "telegram.secret=nao-usado-no-teste",
        "quantia.alertas.intervalo-ms=3600000"
})
class IntegracoesHabilitadasTest {

    @MockitoBean private TelegramBot bot;
    @Autowired private NotificadorAlertas notificador;
    @Autowired private TelegramVinculoUseCase vinculo;
    @Autowired private AtivoMercadoUseCase ativos;
    @Autowired private CotacaoMercadoUseCase cotacoes;
    @Autowired private AlertaUsuarioUseCase alertas;

    @Test
    void iniciaComponentesComTelegramHabilitado() {
        assertNotNull(bot);
        assertNotNull(notificador);
    }

    @Test
    @Transactional
    void enviaAlertaParaConversaVinculadaUmaVez() {
        SendResponse resposta = mock(SendResponse.class);
        when(resposta.isOk()).thenReturn(true);
        when(bot.execute(any(SendMessage.class))).thenReturn(resposta);
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setTicket("PETR4");
        ativo.setNome("Petrobras");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        String codigo = vinculo.gerarCodigo(10L);
        vinculo.vincular(codigo, 20L, 30L);
        alertas.criar(10L, "PETR4", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("40"));
        cotacoes.registrar("PETR4", new BigDecimal("40"), LocalDateTime.now(), "teste");

        notificador.verificar();
        notificador.verificar();

        assertEquals(StatusAlertaEnum.DISPARADO, alertas.listar(10L).getFirst().getStatus());
        verify(bot, times(1)).execute(any(SendMessage.class));
    }
}
