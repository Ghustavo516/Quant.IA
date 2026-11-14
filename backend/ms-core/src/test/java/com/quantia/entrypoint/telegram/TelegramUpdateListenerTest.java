package com.quantia.entrypoint.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.MessageSenderPort;
import org.junit.jupiter.api.Test;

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
