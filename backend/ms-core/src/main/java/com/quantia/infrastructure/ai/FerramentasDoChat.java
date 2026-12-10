package com.quantia.infrastructure.ai;

import org.springframework.ai.tool.ToolCallback;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Evita enviar ferramentas em perguntas claramente conceituais. */
public class FerramentasDoChat {

    private static final Pattern PERGUNTA_CONCEITUAL = Pattern.compile(
            "^(o que (e|sao)|qual (e |a )?(a )?diferenca|explique|defina|como funciona)\\b.*");
    private static final Pattern REQUER_DADOS = Pattern.compile(
            "\\b(meu|minha|meus|minhas|carteira|carteiras|alerta|alertas|cotacao|preco|atual" +
                    "|hoje|agora|registrar|registre|criar|crie|excluir|exclua|cancelar|cancele" +
                    "|comprar|vender)\\b|\\b[a-z]{4}[0-9]{1,2}\\b");

    private final List<ToolCallback> ferramentas;

    public FerramentasDoChat(ToolCallback[] ferramentas) {
        this.ferramentas = List.copyOf(Arrays.asList(ferramentas));
    }

    public List<ToolCallback> selecionar(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            return ferramentas;
        }
        String texto = Normalizer.normalize(mensagem, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip();
        if (PERGUNTA_CONCEITUAL.matcher(texto).matches() && !REQUER_DADOS.matcher(texto).find()) {
            return List.of();
        }
        return ferramentas;
    }
}
