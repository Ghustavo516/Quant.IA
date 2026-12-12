package com.quantia.infrastructure.ai;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.util.LinkedHashMap;

/**
 * Sessões limitadas, isoladas por usuário/chat e descartadas após inatividade.
 */
@Component
public class SessoesConversa {

    private final LinkedHashMap<String, Entrada> entradas = new LinkedHashMap<>(16, .75f, true);

    private final int limite;

    private final long ttl;

    private final Clock clock;

    @Autowired
    public SessoesConversa(@Value("${quantia.ia.memoria.max-conversas:200}") int limite,
                           @Value("${quantia.ia.memoria.ttl-minutos:30}") long minutos) {
        this(limite, Duration.ofMinutes(minutos), Clock.systemUTC());
    }

    public SessoesConversa(int limite, Duration ttl, Clock clock) {
        if (limite < 1 || ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("Limites de sessão inválidos");
        }
        this.limite = limite;
        this.ttl = ttl.toMillis();
        this.clock = clock;
    }

    public synchronized EstadoConversa obter(String id) {
        long agora = clock.millis();
        entradas.values().removeIf(entrada -> agora - entrada.acesso() >= ttl);
        var anterior = entradas.get(id);
        var estado = anterior == null ? new EstadoConversa() : anterior.estado();
        entradas.put(id, new Entrada(estado, agora));
        while (entradas.size() > limite) {
            entradas.remove(entradas.keySet().iterator().next());
        }
        return estado;
    }

    private record Entrada(EstadoConversa estado, long acesso) {
    }
}
