package com.quantia.application.gateway;

/**
 * A chamada participa da mesma transação que marca o alerta como disparado.
 */
public interface NotificacaoAlertaGateway {

    void enfileirar(Long alertaId, Long chatId, String mensagem);
}
