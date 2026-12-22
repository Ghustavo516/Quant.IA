package com.quantia.infrastructure.notifications;

import com.quantia.application.usecase.alerta.AlertaNotificacaoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class NotificadorAlertas {

    private static final Logger log = LoggerFactory.getLogger(NotificadorAlertas.class);

    private final AlertaUsuarioRepository repository;

    private final AlertaNotificacaoUseCase useCase;

    private final CotacaoMercadoUseCase cotacoes;

    private final boolean coletarBrapi;

    private final Clock clock;

    private final long backoffMaximoSegundos;

    private final Map<String, Falha> reconexoes = new LinkedHashMap<>();

    @Autowired
    public NotificadorAlertas(
            AlertaUsuarioRepository repository,
            AlertaNotificacaoUseCase useCase,
            CotacaoMercadoUseCase cotacoes,
            @Value("${quantia.alertas.coletar-brapi:true}") boolean coletarBrapi,
            @Value("${quantia.alertas.backoff-maximo-segundos:900}") long maximo) {
        this(repository, useCase, cotacoes, coletarBrapi, maximo, Clock.systemUTC());
    }

    public NotificadorAlertas(
            AlertaUsuarioRepository repository,
            AlertaNotificacaoUseCase useCase,
            CotacaoMercadoUseCase cotacoes,
            boolean coletarBrapi,
            long maximo,
            Clock clock) {
        if (maximo < 60 || maximo > 86400) {
            throw new IllegalArgumentException("Backoff de alertas inválido");
        }
        this.repository = repository;
        this.useCase = useCase;
        this.cotacoes = cotacoes;
        this.coletarBrapi = coletarBrapi;
        this.clock = clock;
        this.backoffMaximoSegundos = maximo;
    }

    @Scheduled(fixedDelayString = "${quantia.alertas.intervalo-ms:60000}")
    public synchronized void verificar() {
        if (coletarBrapi) {
            verificarComBrapi();
            return;
        }
        for (Long id : repository.buscarIdsPorStatus(StatusAlertaEnum.ATIVO)) {
            verificarAlerta(id);
        }
    }

    private void verificarComBrapi() {
        Map<String, List<Long>> alertasPorTicket = new LinkedHashMap<>();
        for (Object[] alerta : repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO)) {
            alertasPorTicket
                    .computeIfAbsent((String) alerta[1], ticket -> new ArrayList<>())
                    .add((Long) alerta[0]);
        }
        reconexoes.keySet().retainAll(alertasPorTicket.keySet());

        for (var entrada : alertasPorTicket.entrySet()) {
            String ticket = entrada.getKey();
            Falha falha = reconexoes.get(ticket);
            if (falha != null && clock.millis() < falha.disponivelEm()) {
                continue;
            }

            CotacaoDomain cotacao;
            try {
                cotacao = cotacoes.consultarCotacao(ticket);
                cotacoes.registrar(
                        ticket,
                        cotacao.getPreco(),
                        cotacao.getData()
                                .toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDateTime(),
                        "BRAPI");
                reconexoes.remove(ticket);
            } catch (RuntimeException exception) {
                registrarFalha(ticket, falha, exception);
                continue;
            }

            for (Long id : entrada.getValue()) {
                try {
                    useCase.verificar(id, cotacao);
                } catch (RuntimeException exception) {
                    log.warn(
                            "Não foi possível processar o alerta {}: {}",
                            id,
                            exception.getClass().getSimpleName());
                }
            }
        }
    }

    private void registrarFalha(String ticket, Falha falha, RuntimeException exception) {
        int tentativas = falha == null ? 1 : Math.min(16, falha.tentativas() + 1);
        long espera = Math.min(backoffMaximoSegundos, 60L << Math.min(10, tentativas - 1));
        reconexoes.put(ticket, new Falha(tentativas, clock.millis() + espera * 1000));
        if (reconexoes.size() > 2000) {
            reconexoes.remove(reconexoes.keySet().iterator().next());
        }
        log.warn(
                "Não foi possível atualizar a cotação de {}: {}",
                ticket,
                exception.getClass().getSimpleName());
    }

    private record Falha(int tentativas, long disponivelEm) {}

    private void verificarAlerta(Long id) {
        try {
            useCase.verificar(id);
        } catch (RuntimeException exception) {
            log.warn(
                    "Não foi possível processar o alerta {}: {}",
                    id,
                    exception.getClass().getSimpleName());
        }
    }
}
