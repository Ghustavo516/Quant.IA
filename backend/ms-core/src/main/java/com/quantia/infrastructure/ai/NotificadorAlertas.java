package com.quantia.infrastructure.ai;

import com.quantia.application.usecase.alerta.AlertaNotificacaoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class NotificadorAlertas {

    private static final Logger log = LoggerFactory.getLogger(NotificadorAlertas.class);
    private final AlertaUsuarioRepository repository;
    private final AlertaNotificacaoUseCase useCase;
    private final CotacaoUseCase cotacoes;
    private final boolean coletarBrapi;

    public NotificadorAlertas(AlertaUsuarioRepository repository, AlertaNotificacaoUseCase useCase,
                              CotacaoUseCase cotacoes,
                              @Value("${quantia.alertas.coletar-brapi:true}") boolean coletarBrapi) {
        this.repository = repository;
        this.useCase = useCase;
        this.cotacoes = cotacoes;
        this.coletarBrapi = coletarBrapi;
    }

    @Scheduled(fixedDelayString = "${quantia.alertas.intervalo-ms:60000}")
    public void verificar() {
        if (coletarBrapi) {
            verificarComBrapi();
            return;
        }
        for (Long id : repository.buscarIdsPorStatus(StatusAlertaEnum.ATIVO)) {
            verificarAlerta(id);
        }
    }

    private void verificarComBrapi() {
        var alertas = repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO);
        Map<String, CotacaoDomain> atualizados = new HashMap<>();
        Set<String> falhos = new HashSet<>();
        for (Object[] alerta : alertas) {
            Long id = (Long) alerta[0];
            String ticket = (String) alerta[1];
            if (!atualizados.containsKey(ticket) && !falhos.contains(ticket)) {
                try {
                    var cotacao = cotacoes.consultaCotacao(ticket);
                    cotacoes.registrar(ticket, cotacao.getPreco(),
                            cotacao.getData().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime(), "BRAPI");
                    atualizados.put(ticket, cotacao);
                } catch (RuntimeException exception) {
                    falhos.add(ticket);
                    log.warn("Não foi possível atualizar a cotação de {}: {}", ticket, exception.getClass().getSimpleName());
                }
            }
            if (atualizados.containsKey(ticket)) {
                try {
                    useCase.verificar(id, atualizados.get(ticket));
                } catch (RuntimeException exception) {
                    log.warn("Não foi possível processar o alerta {}: {}", id, exception.getClass().getSimpleName());
                }
            }
        }
    }

    private void verificarAlerta(Long id) {
            try {
                useCase.verificar(id);
            } catch (RuntimeException exception) {
                log.warn("Não foi possível processar o alerta {}: {}", id, exception.getClass().getSimpleName());
            }
    }
}
