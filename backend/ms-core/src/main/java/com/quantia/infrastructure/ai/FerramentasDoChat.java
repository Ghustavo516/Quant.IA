package com.quantia.infrastructure.ai;

import org.springframework.ai.tool.ToolCallback;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Evita enviar ferramentas em perguntas claramente conceituais.
 */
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
        return selecionar(mensagem, null);
    }

    public List<ToolCallback> selecionar(String mensagem, EstadoConversa estado) {
        if (mensagem == null || mensagem.isBlank()) {
            return ferramentas;
        }
        String texto = Normalizer.normalize(mensagem, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip();
        if (PERGUNTA_CONCEITUAL.matcher(texto).matches() && !REQUER_DADOS.matcher(texto).find()) {
            return List.of();
        }
        boolean carteira = texto.matches(".*\\b(carteiras?|comprei|vendi|compra|venda|lancamento|posicao|investimentos?)\\b.*")
                || (estado != null && estado.pendente() != EstadoConversa.Pendente.NENHUMA);
        boolean alerta = texto.matches(".*\\b(alertas?|avise|avisar|notifique|notificar)\\b.*");
        boolean mercado = texto.matches(".*\\b(cotacao|preco|valor|quanto|ticker|empresa|ativo)\\b.*");
        if (alerta && !carteira && texto.matches(".*\\b(crie|criar|cria)\\b.*\\balerta\\b.*")
                && !texto.matches(".*\\be (?:consulte|mostre|liste|diga)\\b.*")) {
            return ferramentas.stream().filter(t -> t.getToolDefinition().name().equals("criarAlertaPreco")).toList();
        }
        // Mensagens compostas ou ambíguas mantêm a capacidade de escolher todas as ferramentas.
        int assuntos = (carteira ? 1 : 0) + (alerta ? 1 : 0) + (mercado ? 1 : 0);
        if (assuntos != 1) {
            return ferramentas;
        }
        if (carteira) {
            return ferramentas.stream().filter(t -> t.getToolDefinition().name().contains("Carteira")
                    || t.getToolDefinition().name().equals("consultarAtivoMercado")).toList();
        }
        if (alerta) {
            return ferramentas.stream().filter(t -> t.getToolDefinition().name().contains("Alerta")
                    || t.getToolDefinition().name().equals("consultarCotacao")
                    || t.getToolDefinition().name().equals("consultarAtivoMercado")).toList();
        }
        return ferramentas.stream().filter(t -> Set.of("consultarCotacao", "consultarAtivoMercado", "cadastrarAtivoMercado")
                .contains(t.getToolDefinition().name())).toList();
    }
}
