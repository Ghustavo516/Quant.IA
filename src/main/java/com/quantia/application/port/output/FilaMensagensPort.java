package com.quantia.application.port.output;

public interface FilaMensagensPort {

    boolean receber(Integer updateId, Long usuarioId, Long chatId, String mensagem);

    String status();
}
