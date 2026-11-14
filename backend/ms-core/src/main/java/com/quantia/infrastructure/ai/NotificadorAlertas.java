package com.quantia.infrastructure.ai;

import com.quantia.application.usecase.alerta.AlertaNotificacaoUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class NotificadorAlertas {

    private static final Logger log = LoggerFactory.getLogger(NotificadorAlertas.class);
    private final AlertaUsuarioRepository repository;
    private final AlertaNotificacaoUseCase useCase;

    public NotificadorAlertas(AlertaUsuarioRepository repository, AlertaNotificacaoUseCase useCase) {
        this.repository = repository;
        this.useCase = useCase;
    }

    @Scheduled(fixedDelayString = "${quantia.alertas.intervalo-ms:60000}")
    public void verificar() {
        for (Long id : repository.buscarIdsPorStatus(StatusAlertaEnum.ATIVO)) {
            try {
                useCase.verificar(id);
            } catch (RuntimeException exception) {
                log.warn("Não foi possível processar o alerta {}: {}", id, exception.getClass().getSimpleName());
            }
        }
    }
}
