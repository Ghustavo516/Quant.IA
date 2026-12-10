package com.quantia.infrastructure.ai;

import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;

import java.time.Clock;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;

/** Histórico limitado por quantidade de conversas e tempo sem atividade. */
public class MemoriaTemporaria implements ChatMemoryRepository {

    private final LinkedHashMap<String, Entrada> conversas = new LinkedHashMap<>(16, .75f, true);
    private final int limite;
    private final long ttl;
    private final Clock clock;

    public MemoriaTemporaria(int limite, Duration ttl, Clock clock) {
        if (limite < 1 || ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("Limites de memória inválidos");
        }
        this.limite = limite;
        this.ttl = ttl.toMillis();
        this.clock = clock;
    }

    private void expirar() {
        long agora = clock.millis();
        conversas.values().removeIf(e -> agora - e.acesso() >= ttl);
    }

    @Override
    public synchronized List<String> findConversationIds() {
        expirar();
        return List.copyOf(conversas.keySet());
    }

    @Override
    public synchronized List<Message> findByConversationId(String id) {
        expirar();
        var entrada = conversas.get(id);
        if (entrada == null) {
            return List.of();
        }
        conversas.put(id, new Entrada(entrada.mensagens(), clock.millis()));
        return entrada.mensagens();
    }

    @Override
    public synchronized void saveAll(String id, List<Message> mensagens) {
        expirar();
        conversas.put(id, new Entrada(List.copyOf(mensagens), clock.millis()));
        while (conversas.size() > limite) {
            conversas.remove(conversas.keySet().iterator().next());
        }
    }

    @Override
    public synchronized void deleteByConversationId(String id) {
        conversas.remove(id);
    }

    private record Entrada(List<Message> mensagens, long acesso) {
    }
}
