package com.quantia.entrypoint.telegram.handler;

import com.quantia.application.usecase.usuario.TelegramVinculoUseCase;
import com.quantia.domain.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class StartCommandHandler implements TelegramCommandHandler {

    private final TelegramVinculoUseCase vinculoUseCase;

    public StartCommandHandler(TelegramVinculoUseCase vinculoUseCase) {
        this.vinculoUseCase = vinculoUseCase;
    }

    @Override
    public String command() {
        return "/start";
    }

    @Override
    public String execute(String arguments, Long userId, Long chatId) {
        if (arguments == null || arguments.isBlank()) {
            return "Bem-vindo ao Quantia! Gere um código de vínculo na sua conta e envie /start seguido do código.";
        }
        try {
            vinculoUseCase.vincular(arguments, userId, chatId);
            return "Telegram vinculado à sua conta. Como posso ajudar?";
        } catch (BadRequestException exception) {
            return exception.getReason();
        }
    }
}
