package com.quantia.infrastructure.ai;

import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;
import org.springframework.ai.chat.model.ToolContext;

import java.util.function.Supplier;

public record ResultadoFerramenta(String ferramenta, Status status, String mensagem) {

    public enum Status {
        SUCESSO, DADOS_FALTANTES, ERRO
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
        return atributo(contexto, "estadoConversa") instanceof EstadoConversa estado ? estado : null;
    }

    public static Long usuarioId(ToolContext contexto) {
        if (!(atributo(contexto, "usuarioId") instanceof Number id) || id.longValue() <= 0) {
            throw new IllegalStateException("Usuário não identificado");
        }
        return id.longValue();
    }

    public static String alterar(OperacoesIdempotentes operacoes, String chave, String ferramenta,
                                 ToolContext contexto, Supplier<String> acao) {
        return alterar(operacoes, chave, ferramenta, contexto, acao, () -> {
        });
    }

    public static String alterar(OperacoesIdempotentes operacoes, String chave, String ferramenta,
                                 ToolContext contexto, Supplier<String> acao, Runnable aposSucesso) {
        try {
            String resposta = operacoes == null ? acao.get() : operacoes.executar(chave, acao);
            aposSucesso.run();
            return sucesso(contexto, ferramenta, resposta);
        } catch (BadRequestException | ResourceNotFoundException exception) {
            return erro(contexto, ferramenta, exception.getMessage());
        }
    }

    private static Object atributo(ToolContext contexto, String nome) {
        return contexto == null || contexto.getContext() == null ? null : contexto.getContext().get(nome);
    }

    private static String registrar(ToolContext contexto, String ferramenta, Status status, String mensagem) {
        if (atributo(contexto, "registroFerramentas") instanceof RegistroFerramentas registro) {
            registro.resultado(new ResultadoFerramenta(ferramenta, status, mensagem));
        }
        return mensagem;
    }
}
