package com.quantia.infrastructure.ai;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

/**
 * Registra a execução real para não confundir texto gerado com uma alteração concluída.
 */
public class FerramentaMonitorada implements ToolCallback {

    private final ToolCallback delegada;

    public FerramentaMonitorada(ToolCallback delegada) {
        this.delegada = delegada;
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return delegada.getToolDefinition();
    }

    @Override
    public ToolMetadata getToolMetadata() {
        return delegada.getToolMetadata();
    }

    @Override
    public String call(String argumentos) {
        return delegada.call(argumentos);
    }

    @Override
    public String call(String argumentos, ToolContext contexto) {
        if (contexto != null && contexto.getContext().get("registroFerramentas") instanceof RegistroFerramentas registro) {
            try {
                registro.antesDaChamada(getToolDefinition().name(), argumentos);
            } catch (IllegalStateException exception) {
                ResultadoFerramenta.erro(contexto, getToolDefinition().name(),
                        "Parei esta tarefa porque ela exigiu tentativas demais. Confira as operações já confirmadas antes de tentar novamente.");
                throw exception;
            }
        }
        String resultado = delegada.call(argumentos, contexto);
        if (contexto != null && contexto.getContext().get("registroFerramentas") instanceof RegistroFerramentas registro) {
            registro.registrar(getToolDefinition().name());
        }
        return resultado;
    }
}
