package com.quantia.entrypoint.telegram;

import com.quantia.application.port.output.ComandoTelegramPort;
import com.quantia.entrypoint.telegram.handler.TelegramCommandHandler;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Responsavel por obter o comando informado na mensagem enviado pelo telegram e
 * direcionar para o handler
 */
@Component
public class TelegramCommandRouter implements ComandoTelegramPort {

    private final Map<String, TelegramCommandHandler> handlers;

    public TelegramCommandRouter(List<TelegramCommandHandler> handlers) {
        this.handlers = handlers.stream()
                .collect(Collectors.toUnmodifiableMap(TelegramCommandHandler::command, Function.identity()));
    }

    @Override
    public String execute(String message, Long userId, Long chatId) {
        if (message == null || message.isBlank()) {
            return "Mensagem inválida";
        }

        String[] parts = message.trim().split("\\s+", 2);

        String command = parts[0].split("@", 2)[0].toLowerCase(Locale.ROOT);
        String arguments = parts.length > 1 ? parts[1] : "";

        TelegramCommandHandler handler = handlers.get(command);

        if (handler == null) {
            return "Pode conversar comigo por mensagem sobre investimentos ou suas carteiras.";
        }
        return handler.execute(arguments, userId, chatId);
    }
}
