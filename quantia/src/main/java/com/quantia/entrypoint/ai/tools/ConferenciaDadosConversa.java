package com.quantia.entrypoint.ai.tools;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Confere tokens da mensagem, sem estimar valores ou transformar palavras em números. */
final class ConferenciaDadosConversa {
    private static final String NUMERO = "(?<![\\p{L}\\p{N}.,])[-+]?\\d+(?:[.,]\\d+)*(?![\\p{L}\\p{N}]|[.,]\\d)";
    private static final Pattern NUMEROS = Pattern.compile(NUMERO);
    private final String texto;

    ConferenciaDadosConversa(String mensagem) {
        texto = normalizar(mensagem);
    }

    String normalizada() {
        return texto;
    }

    static String normalizar(String valor) {
        return Normalizer.normalize(valor.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("\\s+", " ");
    }

    boolean literal(String valor) {
        return valor != null && !valor.isBlank() && Pattern.compile("(?<![\\p{L}\\p{N}_.-])"
                + Pattern.quote(normalizar(valor)) + "(?![\\p{L}\\p{N}_-]|\\.[\\p{L}\\p{N}])")
                .matcher(texto).find();
    }

    boolean numero(BigDecimal valor) {
        return numeroAposOuAntes(valor, "", "");
    }

    boolean apenasNumero(BigDecimal valor) {
        return texto.matches("[-+]?\\d+(?:[.,]\\d+)*[.!?]?") && numero(valor);
    }

    boolean quantidade(Integer valor, String ticker) {
        if (valor == null) {
            return false;
        }
        String unidade = "\\s+(?:unidades?|acoes|cotas?|papeis)\\b";
        if (ticker != null && !ticker.isBlank()) {
            unidade += "|\\s+(?:de\\s+)?" + Pattern.quote(normalizar(ticker)) + "\\b";
        }
        return numeroAposOuAntes(BigDecimal.valueOf(valor), "", "(?:" + unidade + ")")
                || numeroAposOuAntes(BigDecimal.valueOf(valor),
                    "\\b(?:comprei|vendi|foram|quantidade|qtd|compra de|venda de|adicione|coloque)\\s*:?\\s*", "");
    }

    boolean preco(BigDecimal valor) {
        return numeroAposOuAntes(valor, "(?:r\\$\\s*|\\b(?:por|a|preco(?: unitario)?(?: de)?|valor unitario(?: de)?)\\s*:?\\s*)", "")
                || numeroAposOuAntes(valor, "", "\\s+(?:reais|cada|por unidade)\\b");
    }

    boolean carteiraId(Long id) {
        return id != null && numeroAposOuAntes(BigDecimal.valueOf(id),
            "\\b(?:carteira(?: de)?(?: id)?|id)\\s*[:#]?\\s*", "");
    }

    private boolean numeroAposOuAntes(BigDecimal valor, String antes, String depois) {
        if (valor == null) {
            return false;
        }
        var matcher = NUMEROS.matcher(texto);
        while (matcher.find()) {
            if (!Pattern.compile("(?s).*" + antes + "$").matcher(texto.substring(0, matcher.start())).matches()
                    || !Pattern.compile("(?s)^" + depois + ".*").matcher(texto.substring(matcher.end())).matches()) {
                continue;
            }
            try {
                if (converter(matcher.group()).compareTo(valor) == 0) {
                    return true;
                }
            } catch (NumberFormatException exception) {
                // Token malformado não comprova um valor.
            }
        }
        return false;
    }

    private static BigDecimal converter(String token) {
        if (token.contains(",") && token.contains(".")) {
            token = token.lastIndexOf(',') > token.lastIndexOf('.') ? token.replace(".", "").replace(',', '.')
                : token.replace(",", "");
        } else if (token.contains(",")) {
            token = token.replace(',', '.');
        } else if (token.matches("[-+]?\\d{1,3}(?:\\.\\d{3})+")) {
            token = token.replace(".", "");
        }
        return new BigDecimal(token);
    }
}
