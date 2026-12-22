package com.quantia.entrypoint.ai.tools;

import com.quantia.application.model.EstadoConversa;
import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;

import org.springframework.ai.chat.model.ToolContext;

import java.util.function.Supplier;

final class ContextoFerramenta {

    private ContextoFerramenta() {}

    static EstadoConversa estado(ToolContext contexto) {
        if (contexto != null
                && contexto.getContext().get("estadoConversa") instanceof EstadoConversa estado) {
            return estado;
        }
        return null;
    }

    static Long usuarioId(ToolContext contexto) {
        if (contexto == null
                || !(contexto.getContext().get("usuarioId") instanceof Number id)
                || id.longValue() <= 0) {
            throw new IllegalStateException("Usuário não identificado");
        }
        return id.longValue();
    }

    static String alterar(
            OperacoesIdempotentesPort operacoes, String chave, Supplier<String> acao) {
        return alterar(operacoes, chave, acao, () -> {});
    }

    static String alterar(
            OperacoesIdempotentesPort operacoes,
            String chave,
            Supplier<String> acao,
            Runnable aposSucesso) {
        try {
            String resposta = operacoes.executar(chave, acao);
            aposSucesso.run();
            return resposta;
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return exception.getMessage();
        }
    }
}
