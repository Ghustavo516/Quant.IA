package com.quantia.infrastructure.ai;

import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Histórico limitado por quantidade de conversas e tempo sem atividade.
 */
public class MemoriaTemporaria implements ChatMemoryRepository {

    private final LinkedHashMap<String, Entrada> conversas = new LinkedHashMap<>(16, .75f, true);

    private final int limite;

    private final long ttl;

    private final Clock clock;

    private final int maxCaracteres;

    public MemoriaTemporaria(int limite, Duration ttl, Clock clock) {
        this(limite, ttl, clock, 8000);
    }

    public MemoriaTemporaria(int limite, Duration ttl, Clock clock, int maxCaracteres) {
        if (limite < 1 || ttl.isNegative() || ttl.isZero() || maxCaracteres < 1) {
            throw new IllegalArgumentException("Limites de memória inválidos");
        }
        this.limite = limite;
        this.ttl = ttl.toMillis();
        this.clock = clock;
        this.maxCaracteres = maxCaracteres;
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
        var limitadas = new ArrayList<>(mensagens);
        // Remove rodadas inteiras para não deixar respostas de ferramentas órfãs.
        while (limitadas.stream().mapToLong(m -> m.toString().length()).sum() > maxCaracteres) {
            int proxima = -1;
            for (int i = 1; i < limitadas.size(); i++) {
                if (limitadas.get(i) instanceof UserMessage) {
                    proxima = i;
                    break;
                }
            }
            if (proxima < 0) {
                limitadas.clear();
                break;
            }
            limitadas.subList(0, proxima).clear();
        }
        conversas.put(id, new Entrada(List.copyOf(limitadas), clock.millis()));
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
