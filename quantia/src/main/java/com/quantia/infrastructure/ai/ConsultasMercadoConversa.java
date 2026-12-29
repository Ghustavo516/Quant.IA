package com.quantia.infrastructure.ai;

import com.quantia.application.model.EstadoConversa;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Consultas reconhecidas usam dados do backend; o modelo não redige preços ou tickers. */
@Component
public class ConsultasMercadoConversa {
    private static final Pattern MUTACAO = Pattern.compile("\\b(cadastr\\w*|registr\\w*|compr\\w*|vend\\w*|venda|alert\\w*|carteira\\w*|posic\\w*|saldo|lancamento\\w*|exclu\\w*|cancel\\w*|renome\\w*)\\b");
    private static final Pattern PRECO = Pattern.compile("\\b(cotacao|cotacoes|preco|precos|fechamento|fechou|fechada|fecharam|valor|custa|custando)\\b|quanto\\s+vale");
    private static final Pattern EMPRESA = Pattern.compile("(?:\\b(?:sobre|acerca de)\\s+|^(?:o\\s+)?banco\\s+)(.+)");
    private static final Pattern ATIVO_PRECO = Pattern.compile("(?:\\b(?:cotacao|preco|valor|fechamento)\\s+(?:(?:atual|hoje|diario|da|do|de|das|dos|uma?|acoes|acao|empresa|banco)\\s+)*|\\b(?:vale|custa|custando|fechou)\\s+(?:(?:a|o|as|os|da|do|de|acao|acoes)\\s+)*)(.+)");
    private static final Pattern TICKER = Pattern.compile("(?i)(?<![a-z0-9])(?:[a-z][a-z0-9]{3}[0-9]{1,2}f?(?:\\.sa)?|[a-z]{1,6}\\.[a-z]{1,3}|\\^[a-z0-9]{1,10})(?![a-z0-9])");
    private static final Pattern DIA = Pattern.compile("\\b(\\d{4}-\\d{2}-\\d{2})\\b");
    private static final Pattern TICKERS_EXPLICITOS = Pattern.compile("(?<![a-zA-Z0-9])(?:(?i:[a-z][a-z0-9]{3}[0-9]{1,2}f?(?:\\.sa)?)|[A-Z]{2,6}(?:[.\\-][A-Z0-9]{1,5})?)(?![a-zA-Z0-9])");
    private final CotacaoMercadoTools tools;

    public ConsultasMercadoConversa(CotacaoMercadoTools tools) {
        this.tools = tools;
    }

    public Optional<String> responder(String mensagem, EstadoConversa estado, ToolContext contexto) {
        mensagem = mensagem.strip();
        String texto = normalizar(mensagem);
        if (MUTACAO.matcher(texto).find() || hipotetico(mensagem)) {
            estado.consultaMercado(null, null);
            return Optional.empty();
        }
        // Explicações de conceitos não são consultas ao preço de uma empresa.
        if (texto.matches(".*\\b(o que e|o que sao|como funciona|explique)\\b.*")
                && !texto.contains("sobre a empresa") && !texto.contains("sobre o banco")) {
            estado.consultaMercado(null, null);
            return Optional.empty();
        }
        String tipo = null;
        String termo = null;
        String data = null;
        Matcher ticker = TICKER.matcher(mensagem);
        if (PRECO.matcher(texto).find()) {
            tipo = texto.matches(".*\\b(fech\\w*)\\b.*") ? "FECHAMENTO" : "COTACAO";
            if (ticker.find()) {
                termo = ticker.group().toUpperCase(Locale.ROOT).replaceFirst("\\.SA$", "");
            } else {
                Matcher nome = ATIVO_PRECO.matcher(texto);
                if (nome.find()) {
                    termo = limpar(mensagem.substring(nome.start(1), nome.end(1)));
                }
                if (termo != null && normalizar(termo).matches("^(?:que )?(?:ela |ele |dela |dele )?fechou\\b.*")) {
                    termo = null;
                }
            }
            Matcher dia = DIA.matcher(texto);
            data = dia.find() ? dia.group(1) : texto.contains("hoje") ? "hoje" : texto.contains("ontem") ? "ontem" : null;
        } else if (ticker.matches() || (mensagem.strip().matches("[A-Z]{1,6}(?:[.\\-][A-Z0-9]{1,5})?")
                && !mensagem.strip().matches("OI|OLA|OK|SIM|NAO|BRL|USD|FII|ETF|IPCA|SELIC"))) {
            termo = mensagem.strip().toUpperCase(Locale.ROOT).replaceFirst("\\.SA$", "");
            tipo = "FECHAMENTO".equals(estado.consultaMercado()) ? "FECHAMENTO" : "COTACAO";
            data = estado.dataMercado();
        } else if (texto.matches("^(?:me )?(?:mostre|mostra|veja|busque|consulte|pode mostrar|sim|vai la|quero ver|pode buscar).*")
                && estado.consultaMercado() != null) {
            tipo = "PESQUISA".equals(estado.consultaMercado()) ? "COTACAO" : estado.consultaMercado();
            data = estado.dataMercado();
        } else {
            Matcher empresa = EMPRESA.matcher(texto);
            if (empresa.find()) {
                termo = limpar(mensagem.substring(empresa.start(1), empresa.end(1)));
                if (termo != null && normalizar(termo).matches("(?:renda fixa|renda variavel|dividendos|juros|inflacao|acoes|uma acao|investimentos|tesouro.*|ipca|selic)")) {
                    estado.consultaMercado(null, null);
                    return Optional.empty();
                }
                tipo = "PESQUISA";
            }
        }
        if (tipo == null) {
            estado.consultaMercado(null, null);
            return Optional.empty();
        }
        estado.consultaMercado(tipo, data);
        var tickers = TICKERS_EXPLICITOS.matcher(mensagem).results().map(m -> m.group().toUpperCase(Locale.ROOT)
                .replaceFirst("\\.SA$", "")).filter(t -> !t.matches("OI|OLA|OK|SIM|NAO|BRL|USD|FII|ETF|IPCA|SELIC|EUA"))
                .distinct().toList();
        if (tickers.size() > 1 && !"PESQUISA".equals(tipo)) {
            if (tickers.size() > 5) {
                return Optional.of("Envie até cinco tickers por consulta para eu verificar cada um.");
            }
            StringBuilder respostas = new StringBuilder();
            for (String codigo : tickers) {
                if (!respostas.isEmpty()) {
                    respostas.append("\n\n");
                }
                respostas.append("FECHAMENTO".equals(tipo) ? tools.consultarFechamento(codigo, data, contexto)
                    : tools.consultarComContexto(codigo, contexto));
            }
            return Optional.of(respostas.toString());
        }
        String resultado = switch (tipo) {
            case "PESQUISA" -> tools.pesquisarAtivos(termo, contexto);
            case "FECHAMENTO" -> tools.consultarFechamento(termo, data, contexto);
            default -> tools.consultarComContexto(termo, contexto);
        };
        return Optional.of(resultado);
    }

    private static String limpar(String termo) {
        String limpo = termo.replaceAll("(?iu)^(?:(?:a|o|as|os|da|do|de|empresa|banco|acao|ações|ações da|ação)\\s+)+", "")
                .replaceAll("[,;!?].*$", "")
                .replaceAll("(?iu)\\s+(?:hoje|agora|ontem|na bolsa|na b3|na nasdaq|na nasdarq|nos eua|no brasil|em \\d{4}-\\d{2}-\\d{2}|entao|então|por favor)\\b.*$", "")
                .replaceAll("[?!.,;:]+$", "").strip();
        String normalizado = normalizar(limpo);
        return limpo.isBlank() || normalizado.matches("(?:dela|dele|deles|delas|ela|ele|isso|mesmo assim|bolsa(?: de valores)?|acao|acoes|hoje|ontem)")
                || normalizado.matches("^(?:hoje|ontem|agora)\\b.*")
            ? null : limpo;
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    static boolean hipotetico(String texto) {
        String normalizado = normalizar(texto);
        return normalizado.matches(".*\\b(exemplo|hipotetic\\w*|simul\\w*)\\b.*")
                && !normalizado.matches(".*\\b(hoje|atual|real|agora|consulte|consultei|verdade)\\b.*");
    }
}
