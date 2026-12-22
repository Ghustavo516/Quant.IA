package com.quantia.infrastructure.idempotency;

/**
 * Identidade da atualização recebida; nunca aceita um identificador gerado pelo
 * modelo.
 */
public final class ContextoExecucao {

    private static final ThreadLocal<String> ATUAL = new ThreadLocal<>();

    private ContextoExecucao() {
    }

    public static String atual() {
        return ATUAL.get();
    }

    public static void definir(String id) {
        ATUAL.set(id);
    }

    public static void limpar() {
        ATUAL.remove();
    }
}
