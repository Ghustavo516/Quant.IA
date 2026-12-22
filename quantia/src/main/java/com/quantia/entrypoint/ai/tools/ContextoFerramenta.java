package com.quantia.entrypoint.ai.tools;

import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.infrastructure.ai.EstadoConversa;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;
import org.springframework.ai.chat.model.ToolContext;

import java.util.function.Supplier;

final class ContextoFerramenta {

    private ContextoFerramenta() {
    }

    static EstadoConversa estado(ToolContext contexto) {
        if (contexto != null && contexto.getContext().get("estadoConversa") instanceof EstadoConversa estado) {
            return estado;
        }
        return null;
    }

    static Long usuarioId(ToolContext contexto) {
        if (contexto == null || !(contexto.getContext().get("usuarioId") instanceof Number id) || id.longValue() <= 0) {
            throw new IllegalStateException("Usuário não identificado");
        }
        return id.longValue();
    }

    static String alterar(OperacoesIdempotentes operacoes, String chave, Supplier<String> acao) {
        return alterar(operacoes, chave, acao, () -> {});
    }

    static String alterar(OperacoesIdempotentes operacoes, String chave, Supplier<String> acao, Runnable aposSucesso) {
        try {
            String resposta = operacoes.executar(chave, acao);
            aposSucesso.run();
            return resposta;
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }
}
