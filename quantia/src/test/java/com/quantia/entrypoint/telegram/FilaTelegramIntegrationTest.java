package com.quantia.entrypoint.telegram;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.infrastructure.database.enums.EstadoTarefaTelegramEnum;
import com.quantia.infrastructure.database.repository.OperacaoExecutadaRepository;
import com.quantia.infrastructure.database.repository.TarefaTelegramRepository;
import com.quantia.infrastructure.idempotency.ContextoExecucao;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;
import com.quantia.infrastructure.telegram.FilaTelegram;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:tarefas;MODE=MySQL;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "telegram.enabled=false"
        })
class FilaTelegramIntegrationTest {

    @Autowired private TarefaTelegramRepository tarefas;

    @Autowired private OperacaoExecutadaRepository registros;

    @Autowired private OperacoesIdempotentes operacoes;

    @Autowired private PlatformTransactionManager manager;

    @Autowired private CarteiraUsuarioUseCase carteiras;

    @Autowired private UsuarioTelegramUseCase usuarios;

    private ChatbotUseCase chatbot;

    private MessageSenderPort sender;

    private TelegramCommandRouter router;

    private FilaTelegram fila;

    @BeforeEach
    void preparar() {
        tarefas.deleteAll();
        registros.deleteAll();
        chatbot = mock(ChatbotUseCase.class);
        sender = mock(MessageSenderPort.class);
        router = mock(TelegramCommandRouter.class);
        fila =
                new FilaTelegram(
                        tarefas, operacoes, router, chatbot, sender, manager, 100, "123:nao-usado");
    }

    @AfterEach
    void encerrar() {
        fila.encerrar();
        ContextoExecucao.limpar();
    }

    @Test
    void atualizacaoRepetidaNaoExecutaDuasVezes() {
        when(chatbot.execute(20L, 10L, "pedido")).thenReturn("feito");
        assertTrue(fila.receber(1, 20L, 10L, "pedido"));
        assertTrue(fila.receber(1, 20L, 10L, "pedido"));
        verify(sender, timeout(5000)).sendMessage(10L, "feito");
        fila.encerrar();
        verify(chatbot, times(1)).execute(20L, 10L, "pedido");
        assertEquals(1, tarefas.count());
    }

    @Test
    void resultadoDaOperacaoEGravacaoSaoAtomicos() {
        Long usuario = usuarios.obterOuCriar(120L, 120L).getIdUsuario();
        int antes = carteiras.listarResumo(usuario).size();
        ContextoExecucao.definir("teste:atomicidade");
        assertThrows(
                IllegalStateException.class,
                () ->
                        operacoes.executar(
                                "falha",
                                () -> {
                                    carteiras.criar(usuario, "Não pode persistir");
                                    throw new IllegalStateException("falha simulada");
                                }));
        assertEquals(antes, carteiras.listarResumo(usuario).size());
        assertTrue(operacoes.resultados("teste:atomicidade").isEmpty());

        String primeira =
                operacoes.executar(
                        "criar", () -> "Carteira " + carteiras.criar(usuario, "Única").getId());
        assertEquals(primeira, operacoes.executar("criar", () -> fail("Não pode repetir")));
        assertEquals(antes + 1, carteiras.listarResumo(usuario).size());
    }

    @Test
    void recuperacaoUsaResultadosConfirmadosSemPlanejarOutraVez() {
        ContextoExecucao.definir("123:2");
        operacoes.executar("operacao", () -> "Compra registrada");
        ContextoExecucao.limpar();
        assertTrue(fila.receber(2, 20L, 10L, "registre a compra"));
        verify(sender, timeout(5000)).sendMessage(eq(10L), contains("Compra registrada"));
        verifyNoInteractions(chatbot);
    }

    @Test
    void comandoDeOutraConversaNaoEsperaInferenciaMasMesmaConversaMantemOrdem() throws Exception {
        var entrou = new CountDownLatch(1);
        var liberar = new CountDownLatch(1);
        when(chatbot.execute(20L, 10L, "lento"))
                .thenAnswer(
                        i -> {
                            entrou.countDown();
                            assertTrue(liberar.await(5, TimeUnit.SECONDS));
                            return "concluído";
                        });
        when(router.execute("/ajuda", 30L, 30L)).thenReturn("ajuda");
        when(router.execute("/status", 20L, 10L)).thenReturn("status");
        try {
            fila.receber(3, 20L, 10L, "lento");
            assertTrue(entrou.await(3, TimeUnit.SECONDS));
            fila.receber(4, 20L, 10L, "/status");
            fila.receber(5, 30L, 30L, "/ajuda");
            verify(sender, timeout(3000)).sendMessage(30L, "ajuda");
            verify(router, never()).execute("/status", 20L, 10L);
        } finally {
            liberar.countDown();
        }
        verify(sender, timeout(3000)).sendMessage(10L, "concluído");
        fila.despachar();
        verify(sender, timeout(3000)).sendMessage(10L, "status");
    }

    @Test
    void falhaNoEnvioRepeteSomenteResposta() {
        when(chatbot.execute(20L, 10L, "pedido")).thenReturn("feito");
        doThrow(new IllegalStateException("rede"))
                .doNothing()
                .when(sender)
                .sendMessage(10L, "feito");
        fila.receber(6, 20L, 10L, "pedido");
        verify(sender, timeout(3000)).sendMessage(10L, "feito");
        fila.encerrar();
        var tarefa = tarefas.findAll().getFirst();
        assertEquals(EstadoTarefaTelegramEnum.CONCLUIDA, tarefa.getEstado());
        assertFalse(tarefa.isEntregue());
        tarefa.setProximaTentativa(LocalDateTime.now().minusMinutes(1));
        tarefas.saveAndFlush(tarefa);
        fila =
                new FilaTelegram(
                        tarefas, operacoes, router, chatbot, sender, manager, 100, "123:nao-usado");
        fila.recuperar();
        fila.despachar();
        verify(sender, timeout(3000).times(2)).sendMessage(10L, "feito");
        verify(chatbot, times(1)).execute(20L, 10L, "pedido");
    }
}
