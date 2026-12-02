package com.quantia;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.application.usecase.usuario.UsuarioUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.ai.NotificadorAlertas;
import com.quantia.application.port.output.BrapiPort;
import com.quantia.domain.model.BrapiDomain;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:integracoes;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
        "spring.ai.ollama.chat.model=qwen3:1.7b",
        "telegram.enabled=true", "telegram.secret=nao-usado-no-teste",
        "quantia.alertas.intervalo-ms=3600000"
})
class IntegracoesHabilitadasTest {

    @MockitoBean private TelegramBot bot;
    @MockitoBean private BrapiPort brapi;
    @Autowired private NotificadorAlertas notificador;
    @Autowired private UsuarioUseCase vinculo;
    @Autowired private AtivoMercadoUseCase ativos;
    @Autowired private CotacaoUseCase cotacoes;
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
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("PETR4");
        ativo.setNome("Petrobras");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        Long usuarioId = vinculo.obterOuCriar(20L, 30L).getIdUsuario();
        alertas.criar(usuarioId, "PETR4", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("40"));
        cotacoes.registrar("PETR4", new BigDecimal("10"), LocalDateTime.now(), "teste");
        BrapiDomain respostaBrapi = mock(BrapiDomain.class);
        when(respostaBrapi.getAtivo()).thenReturn("PETR4");
        when(respostaBrapi.getValorAtual()).thenReturn(new BigDecimal("40"));
        when(respostaBrapi.getData()).thenReturn(new Date());
        when(brapi.consultaByAtivo("PETR4")).thenReturn(respostaBrapi);

        notificador.verificar();
        notificador.verificar();

        assertEquals(StatusAlertaEnum.DISPARADO, alertas.listar(usuarioId).getFirst().getStatus());
        verify(bot, times(1)).execute(any(SendMessage.class));
        verify(brapi, times(1)).consultaByAtivo("PETR4");
    }
}
