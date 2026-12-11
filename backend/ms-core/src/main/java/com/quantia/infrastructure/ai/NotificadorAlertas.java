package com.quantia.infrastructure.ai;

import com.quantia.application.usecase.alerta.AlertaNotificacaoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class NotificadorAlertas {

    private static final Logger log = LoggerFactory.getLogger(NotificadorAlertas.class);

    private final AlertaUsuarioRepository repository;

    private final AlertaNotificacaoUseCase useCase;

    private final CotacaoUseCase cotacoes;

    private final boolean coletarBrapi;

    private final Clock clock;

    private final long backoffMaximoSegundos;

    private final Map<String, Falha> reconexoes = new LinkedHashMap<>();

    public NotificadorAlertas(AlertaUsuarioRepository repository, AlertaNotificacaoUseCase useCase,
                              CotacaoUseCase cotacoes,
                              @Value("${quantia.alertas.coletar-brapi:true}") boolean coletarBrapi) {
        this(repository, useCase, cotacoes, coletarBrapi, 900, Clock.systemUTC());
    }

    @Autowired
    public NotificadorAlertas(AlertaUsuarioRepository repository, AlertaNotificacaoUseCase useCase,
                              CotacaoUseCase cotacoes,
                              @Value("${quantia.alertas.coletar-brapi:true}") boolean coletarBrapi,
                              @Value("${quantia.alertas.backoff-maximo-segundos:900}") long maximo) {
        this(repository, useCase, cotacoes, coletarBrapi, maximo, Clock.systemUTC());
    }

    public NotificadorAlertas(AlertaUsuarioRepository repository, AlertaNotificacaoUseCase useCase,
                              CotacaoUseCase cotacoes, boolean coletarBrapi, long maximo, Clock clock) {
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
        var alertas = repository.buscarIdsETicketsPorStatus(StatusAlertaEnum.ATIVO);
        var ativos = alertas.stream().map(a -> (String) a[1]).collect(Collectors.toSet());
        reconexoes.keySet().retainAll(ativos);
        Map<String, CotacaoDomain> atualizados = new HashMap<>();
        Set<String> falhos = new HashSet<>();
        for (Object[] alerta : alertas) {
            Long id = (Long) alerta[0];
            String ticket = (String) alerta[1];
            if (!atualizados.containsKey(ticket) && !falhos.contains(ticket)) {
                var falha = reconexoes.get(ticket);
                if (falha != null && clock.millis() < falha.disponivelEm()) {
                    falhos.add(ticket);
                    continue;
                }
                try {
                    var cotacao = cotacoes.consultaCotacao(ticket);
                    cotacoes.registrar(ticket, cotacao.getPreco(),
                            cotacao.getData().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime(), "BRAPI");
                    atualizados.put(ticket, cotacao);
                    reconexoes.remove(ticket);
                } catch (RuntimeException exception) {
                    falhos.add(ticket);
                    int tentativas = falha == null ? 1 : Math.min(16, falha.tentativas() + 1);
                    long espera = Math.min(backoffMaximoSegundos, 60L << Math.min(10, tentativas - 1));
                    reconexoes.put(ticket, new Falha(tentativas, clock.millis() + espera * 1000));
                    if (reconexoes.size() > 2000) {
                        reconexoes.remove(reconexoes.keySet().iterator().next());
                    }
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

    private record Falha(int tentativas, long disponivelEm) {
    }

    private void verificarAlerta(Long id) {
        try {
            useCase.verificar(id);
        } catch (RuntimeException exception) {
            log.warn("Não foi possível processar o alerta {}: {}", id, exception.getClass().getSimpleName());
        }
    }
}
