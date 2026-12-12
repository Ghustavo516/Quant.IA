package com.quantia.infrastructure.ai;

import org.springframework.ai.chat.model.ToolContext;

/**
 * Resultado produzido pela aplicação, distinto do texto ou da decisão do modelo.
 */
public record ResultadoFerramenta(String ferramenta, Status status, String mensagem) {
    public enum Status {SUCESSO, DADOS_FALTANTES, ERRO}

    private static String registrar(ToolContext contexto, String ferramenta, Status status, String mensagem) {
        if (contexto != null && contexto.getContext().get("registroFerramentas") instanceof RegistroFerramentas registro) {
            registro.resultado(new ResultadoFerramenta(ferramenta, status, mensagem));
        }
        return mensagem;
    }

    public static String sucesso(ToolContext contexto, String ferramenta, String mensagem) {
        return registrar(contexto, ferramenta, Status.SUCESSO, mensagem);
    }

    public static String erro(ToolContext contexto, String ferramenta, String mensagem) {
        return registrar(contexto, ferramenta, Status.ERRO, mensagem);
    }

    public static String faltantes(ToolContext contexto, String ferramenta, String mensagem) {
        return registrar(contexto, ferramenta, Status.DADOS_FALTANTES, mensagem);
    }

    public static EstadoConversa estado(ToolContext contexto) {
        return contexto != null && contexto.getContext().get("estadoConversa") instanceof EstadoConversa e ? e : null;
    }
}
