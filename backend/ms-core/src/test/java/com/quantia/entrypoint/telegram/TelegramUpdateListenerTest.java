package com.quantia.entrypoint.telegram;

import com.pengrad.telegrambot.ExceptionHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.TelegramException;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.ResponseParameters;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.request.GetUpdates;
import com.pengrad.telegrambot.response.BaseResponse;
import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.MessageSenderPort;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.List;

import static org.mockito.Mockito.*;

class TelegramUpdateListenerTest {

    private final TelegramBot bot = mock(TelegramBot.class);

    private final TelegramCommandRouter router = mock(TelegramCommandRouter.class);

    private final MessageSenderPort sender = mock(MessageSenderPort.class);

    private final ChatbotUseCase chatbot = mock(ChatbotUseCase.class);

    private final TelegramUpdateListener listener = new TelegramUpdateListener(bot, router, sender, chatbot);

    @Test
    void naoConsultaDadosEmGrupo() {
        listener.processUpdate(update(Chat.Type.group, "minha carteira"));

        verifyNoInteractions(chatbot, router);
        verify(sender).sendMessage(10L, "Por segurança, fale comigo em uma conversa privada.");
    }

    @Test
    void encaminhaMensagemPrivadaComIdentidadeDoRemetente() {
        when(chatbot.execute(20L, 10L, "minha carteira")).thenReturn("sua carteira");

        listener.processUpdate(update(Chat.Type.Private, "minha carteira"));

        verify(chatbot).execute(20L, 10L, "minha carteira");
        verify(sender).sendMessage(10L, "sua carteira");
    }

    @Test
    void respondeSemDetalhesInternosQuandoOAssistenteFalha() {
        when(chatbot.execute(20L, 10L, "minha carteira")).thenThrow(new IllegalStateException("detalhe interno"));
        listener.processUpdate(update(Chat.Type.Private, "minha carteira"));
        verify(sender).sendMessage(10L, "Não foi possível processar sua mensagem agora. Tente novamente.");
    }

    @Test
    void falhaNoEnvioNaoRepeteOperacaoNemInterrompeOutrasMensagens() {
        when(chatbot.execute(20L, 10L, "primeira")).thenReturn("registrado");
        when(chatbot.execute(20L, 10L, "segunda")).thenReturn("consultado");
        doThrow(new IllegalStateException("falha de rede")).when(sender).sendMessage(10L, "registrado");
        int resultado = listener.processUpdates(List.of(update(Chat.Type.Private, "primeira"), update(Chat.Type.Private, "segunda")));
        Assertions.assertEquals(UpdatesListener.CONFIRMED_UPDATES_ALL, resultado);
        verify(chatbot, times(1)).execute(20L, 10L, "primeira");
        verify(sender).sendMessage(10L, "consultado");
    }

    @Test
    void ignoraAtualizacaoSemMensagem() {
        listener.processUpdate(null);
        listener.processUpdate(mock(Update.class));
        verifyNoInteractions(chatbot, router, sender);
    }

    @Test
    void iniciaRecebimentoComLongPolling() {
        listener.start();
        ArgumentCaptor<GetUpdates> request = ArgumentCaptor.forClass(GetUpdates.class);
        verify(bot).setUpdatesListener(any(UpdatesListener.class), any(ExceptionHandler.class), request.capture());
        Assertions.assertEquals(30, request.getValue().getTimeoutSeconds());
        Assertions.assertEquals(50, request.getValue().getLimit());
    }

    @Test
    void respeitaPrazoInformadoPeloTelegramSemDormirNoTeste() {
        TelegramUpdateListener observado = spy(listener);
        doNothing().when(observado).aguardar(anyLong());
        observado.tratarFalha(erro(429, 5));
        verify(observado).aguardar(5);
        observado.tratarFalha(erro(429, 90));
        verify(observado).aguardar(90);
    }

    @Test
    void falhasTemporariasTemEsperaProgressivaLimitada() {
        TelegramException exception = erro(502, null);
        for (long espera : List.of(2L, 4L, 8L, 16L, 30L, 30L)) {
            Assertions.assertEquals(espera, listener.calcularEspera(exception));
        }
        listener.processUpdates(List.of());
        Assertions.assertEquals(2, listener.calcularEspera(new TelegramException(new SocketTimeoutException())));
    }

    @Test
    void conflitoOuTokenInvalidoInterrompemPollingSemNovasTentativas() {
        TelegramUpdateListener observado = spy(listener);
        observado.tratarFalha(erro(409, null));
        verify(bot).removeGetUpdatesListener();
        verify(observado, never()).aguardar(anyLong());
        reset(bot);
        observado.tratarFalha(erro(401, null));
        verify(bot).removeGetUpdatesListener();
    }

    @Test
    void encerramentoLiberaEsperaDeRecuperacao() {
        listener.stop();
        Assertions.assertTimeoutPreemptively(Duration.ofSeconds(1), () -> listener.aguardar(90));
    }

    private TelegramException erro(int codigo, Integer espera) {
        BaseResponse response = mock(BaseResponse.class);
        when(response.errorCode()).thenReturn(codigo);
        if (espera != null) {
            ResponseParameters parameters = mock(ResponseParameters.class);
            when(parameters.retryAfter()).thenReturn(espera);
            when(response.parameters()).thenReturn(parameters);
        }
        return new TelegramException("Erro simulado", response);
    }

    private Update update(Chat.Type type, String text) {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        User user = mock(User.class);
        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn(text);
        when(message.from()).thenReturn(user);
        when(message.chat()).thenReturn(chat);
        when(chat.type()).thenReturn(type);
        when(chat.id()).thenReturn(10L);
        when(user.id()).thenReturn(20L);
        return update;
    }
}
