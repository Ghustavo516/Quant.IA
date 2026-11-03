package com.quantia.infrastructure.ai.tools;

import org.springframework.ai.chat.model.ToolContext;

final class ToolContextSupport {

    private static final String TELEGRAM_USER_ID = "telegramUserId";
    private static final String CONVERSATION_ID = "conversationId";

    private ToolContextSupport() {
    }

    static Long requireTelegramUserId(ToolContext context) {
        if (context == null || context.getContext() == null) {
            throw new IllegalStateException("Contexto do usuário não foi informado");
        }

        Object value = context.getContext().get(TELEGRAM_USER_ID);
        if (!(value instanceof Number number) || number.longValue() <= 0) {
            throw new IllegalStateException("Identificação do usuário inválida");
        }
        return number.longValue();
    }

    static String requireConversationId(ToolContext context) {
        if (context == null || context.getContext() == null) {
            throw new IllegalStateException("Contexto da conversa não foi informado");
        }
        Object value = context.getContext().get(CONVERSATION_ID);
        if (!(value instanceof String conversationId) || conversationId.isBlank()) {
            throw new IllegalStateException("Identificação da conversa inválida");
        }
        return conversationId;
    }
}
