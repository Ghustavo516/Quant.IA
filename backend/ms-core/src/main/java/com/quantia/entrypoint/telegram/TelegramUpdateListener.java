package com.quantia.entrypoint.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.MessageSenderPort;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**Responsavel por receber as mensagens do telegram*/
@Component
public class TelegramUpdateListener {

    private final TelegramBot telegramBot;
    private final TelegramCommandRouter router;
    private final MessageSenderPort port;
    private final ChatbotUseCase chatbotUseCase;

    public TelegramUpdateListener(TelegramBot telegramBot, TelegramCommandRouter router,
                                  MessageSenderPort port, ChatbotUseCase chatbotUseCase) {
        this.telegramBot = telegramBot;
        this.router = router;
        this.port = port;
        this.chatbotUseCase = chatbotUseCase;
    }

    @PostConstruct
    public void start(){
        telegramBot.setUpdatesListener(updates -> {
            for(Update update: updates){
                processUpdate(update);
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        }, exception -> {
            System.err.println("Erro ao receber mensagens do Telegram: " + exception.getMessage());
        });
    }

    private void processUpdate(Update update){

        if(update.message() == null || update.message().text() == null || update.message().from() == null){
            return;
        }

        Long chatId = update.message().chat().id();
        Long telegramUserId = update.message().from().id();
        String message = update.message().text();

        String response;
        if(message.startsWith("/")){
            response = router.execute(message, telegramUserId);
        }else{
            response = chatbotUseCase.execute(telegramUserId, chatId, message);
        }

        if(response != null && !response.isBlank()){
            port.sendMessage(chatId, response);
        }
    }

    @PreDestroy
    public void stop(){
        telegramBot.removeGetUpdatesListener();
    }
}
