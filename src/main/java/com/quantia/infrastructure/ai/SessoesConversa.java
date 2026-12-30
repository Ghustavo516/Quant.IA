package com.quantia.infrastructure.ai;

import com.quantia.application.model.EstadoConversa;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;

@Component
public class SessoesConversa {

    private final LinkedHashMap<String, Entrada> entradas = new LinkedHashMap<>(16, .75f, true);
    private final int limite;
    private final Duration ttl;
    private final int maxMensagens;
    private final int maxCaracteres;
    private final Clock clock;

    @Autowired
    public SessoesConversa(@Value("${quantia.ia.memoria.max-conversas:200}") int limite,
                           @Value("${quantia.ia.memoria.ttl-minutos:30}") long minutos,
                           @Value("${quantia.ia.memoria.max-mensagens:12}") int maxMensagens,
                           @Value("${quantia.ia.memoria.max-caracteres:8000}") int maxCaracteres) {
        this(limite, Duration.ofMinutes(minutos), maxMensagens, maxCaracteres, Clock.systemUTC());
    }

    SessoesConversa(int limite, Duration ttl, int maxMensagens, int maxCaracteres, Clock clock) {
        if (limite < 1
                || ttl.isNegative()
                || ttl.isZero()
                || maxMensagens < 1
                || maxCaracteres < 1) {
            throw new IllegalArgumentException("Limites de conversa inválidos");
        }

        this.limite = limite;
        this.ttl = ttl;
        this.maxMensagens = maxMensagens;
        this.maxCaracteres = maxCaracteres;
        this.clock = clock;
    }

    synchronized Sessao obter(String id) {
        long agora = clock.millis();
        entradas.values().removeIf(entrada -> agora - entrada.acesso() >= ttl.toMillis());
        var anterior = entradas.get(id);
        var sessao = anterior == null ? new Sessao(maxMensagens, maxCaracteres) : anterior.sessao();
        entradas.put(id, new Entrada(sessao, agora));
        if (entradas.size() > limite) {
            entradas.pollFirstEntry();
        }
        return sessao;
    }

    private record Entrada(Sessao sessao, long acesso) { }

    static final class Sessao {

        private final EstadoConversa estado = new EstadoConversa();
        private final Deque<Message> historico = new ArrayDeque<>();
        private final int maxMensagens;
        private final int maxCaracteres;
        private long caracteres;

        private Sessao(int maxMensagens, int maxCaracteres) {
            this.maxMensagens = maxMensagens;
            this.maxCaracteres = maxCaracteres;
        }

        EstadoConversa estado() {
            return estado;
        }

        List<Message> historico() {
            return List.copyOf(historico);
        }

        void registrar(String mensagem, String resposta) {
            historico.addLast(new UserMessage(mensagem));
            historico.addLast(new AssistantMessage(resposta));
            caracteres += (long) mensagem.length() + resposta.length();
            while (historico.size() > maxMensagens || caracteres > maxCaracteres) {
                caracteres -=
                        (long) historico.removeFirst().getText().length() + historico.removeFirst().getText().length();
            }
        }
    }
}
