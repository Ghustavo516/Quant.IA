package com.quantia.application.port.output;

public interface ComandoTelegramPort {

    String execute(String mensagem, Long usuarioId, Long chatId);
}
