package com.quantia.infrastructure.database.implementation;

import com.quantia.application.gateway.NotificacaoAlertaGateway;
import com.quantia.infrastructure.database.entities.NotificacaoAlertaEntity;
import com.quantia.infrastructure.database.repository.NotificacaoAlertaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class NotificacaoAlertaGatewayImpl implements NotificacaoAlertaGateway {
    private final NotificacaoAlertaRepository repository;

    public NotificacaoAlertaGatewayImpl(NotificacaoAlertaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enfileirar(Long alertaId, Long chatId, String mensagem) {
        var registro = new NotificacaoAlertaEntity();
        registro.setAlertaId(alertaId);
        registro.setChatId(chatId);
        registro.setMensagem(mensagem);
        repository.save(registro);
    }
}
