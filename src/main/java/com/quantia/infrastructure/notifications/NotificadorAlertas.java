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
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class NotificadorAlertas {

    private static final Logger log = LoggerFactory.getLogger(NotificadorAlertas.class);

    private static final long ESPERA_INICIAL_SEGUNDOS = 60;
    private static final int MAX_TENTATIVAS_BACKOFF = 11;
    private static final int MAX_ATIVOS_COM_FALHA = 2_000;

    private final AlertaUsuarioRepository repository;

    private final AlertaNotificacaoUseCase alertas;

    private final CotacaoMercadoUseCase cotacoes;

    private final boolean coletarBrapi;

    private final Clock clock;

    private final long backoffMaximoSegundos;

    private final LinkedHashMap<String, Falha> falhasPorTicket = new LinkedHashMap<>();

    @Autowired
    public NotificadorAlertas(AlertaUsuarioRepository repository,
                              AlertaNotificacaoUseCase alertas,
                              CotacaoMercadoUseCase cotacoes,
                              @Value("${quantia.alertas.coletar-brapi:true}") boolean coletarBrapi,
                              @Value("${quantia.alertas.backoff-maximo-segundos:900}") long backoffMaximoSegundos) {
        this(repository, alertas, cotacoes, coletarBrapi, backoffMaximoSegundos, Clock.systemUTC());
    }

    public NotificadorAlertas(AlertaUsuarioRepository repository,
                              AlertaNotificacaoUseCase alertas,
                              CotacaoMercadoUseCase cotacoes,
                              boolean coletarBrapi,
                              long backoffMaximoSegundos,
                              Clock clock) {
        if (backoffMaximoSegundos < ESPERA_INICIAL_SEGUNDOS || backoffMaximoSegundos > 86_400) {
            throw new IllegalArgumentException("Backoff de alertas inválido");
        }

        this.repository = repository;
        this.alertas = alertas;
        this.cotacoes = cotacoes;
        this.coletarBrapi = coletarBrapi;
        this.clock = clock;
        this.backoffMaximoSegundos = backoffMaximoSegundos;
    }

    @Scheduled(fixedDelayString = "${quantia.alertas.intervalo-ms:60000}")
    public synchronized void verificar() {
        if (!coletarBrapi) {
            var ids = repository.buscarIdsPorStatus(StatusAlertaEnum.ATIVO);
            verificarAlertas(ids, alertas::verificar);
            return;
        }

        var alertasPorTicket = agruparAlertasPorTicket();
        falhasPorTicket.keySet().retainAll(alertasPorTicket.keySet());
        alertasPorTicket.forEach(this::verificarAlertasDoAtivo);
    }

    private Map<String, List<Long>> agruparAlertasPorTicket() {
        Map<String, List<Long>> alertasPorTicket = new LinkedHashMap<>();
        for (var alerta : repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO)) {
            alertasPorTicket.computeIfAbsent(alerta.getTicket(), ticket -> new ArrayList<>()).add(alerta.getId());
        }
        return alertasPorTicket;
    }

    private void verificarAlertasDoAtivo(String ticket, List<Long> ids) {
        Falha falha = falhasPorTicket.get(ticket);
        if (falha != null && clock.instant().isBefore(falha.proximaTentativa())) {
            return;
        }

        CotacaoDomain cotacao;
        try {
            cotacao = cotacoes.consultarCotacao(ticket);
            var data = LocalDateTime.ofInstant(cotacao.getData().toInstant(), ZoneId.systemDefault());
            cotacoes.registrar(ticket, cotacao.getPreco(), data, "BRAPI");
        } catch (RuntimeException exception) {
            registrarFalha(ticket, falha, exception);
            return;
        }

        falhasPorTicket.remove(ticket);
        verificarAlertas(ids, id -> alertas.verificar(id, cotacao));
    }

    private void registrarFalha(String ticket, Falha falha, RuntimeException exception) {
        int tentativas = falha == null ? 1 : Math.min(MAX_TENTATIVAS_BACKOFF, falha.tentativas() + 1);
        long esperaExponencial = ESPERA_INICIAL_SEGUNDOS << (tentativas - 1);
        long espera = Math.min(backoffMaximoSegundos, esperaExponencial);

        falhasPorTicket.put(ticket, new Falha(tentativas, clock.instant().plusSeconds(espera)));
        if (falhasPorTicket.size() > MAX_ATIVOS_COM_FALHA) {
            falhasPorTicket.pollFirstEntry();
        }

        log.warn("Não foi possível atualizar a cotação de {}: {}", ticket, exception.getClass().getSimpleName());
    }

    private void verificarAlertas(List<Long> ids, Consumer<Long> verificarAlerta) {
        for (Long id : ids) {
            try {
                verificarAlerta.accept(id);
            } catch (RuntimeException exception) {
                log.warn("Não foi possível processar o alerta {}: {}", id, exception.getClass().getSimpleName());
            }
        }
    }

    private record Falha(int tentativas, Instant proximaTentativa) {
    }
}
