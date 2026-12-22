package com.quantia.entrypoint.ai.tools;

import org.springframework.ai.tool.execution.ToolCallResultConverter;

import java.lang.reflect.Type;

/**
 * Mantém o texto produzido pelas ferramentas legível quando devolvido
 * diretamente ao usuário.
 */
public class RespostaTextoConverter implements ToolCallResultConverter {

    @Override
    public String convert(Object result, Type returnType) {
        return result == null ? "" : result.toString();
    }
}
