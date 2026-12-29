package com.quantia.entrypoint.ai.tools;

import com.quantia.application.model.EstadoConversa;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Confere argumentos financeiros com o pedido, antes de autorizar uma gravação. */
public final class ConferenciaAlerta {
    private static final String NUMERO = "(\\d{1,3}(?:\\.\\d{3})+(?:,\\d+)?|\\d+(?:[.,]\\d+)?)";
    private static final String VALOR = "\\s*(?:(?:r\\$|us\\$|brl|usd|eur|gbp|\\$)\\s*)?" + NUMERO + "(?!\\d|[.,]\\d)";
    private static final Map<TipoCondicaoAlertaEnum, String> COMPARADORES = Map.of(
        TipoCondicaoAlertaEnum.MAIOR_IGUAL, "(?:maior ou igual(?: a)?|no minimo|pelo menos|a partir de)",
        TipoCondicaoAlertaEnum.MENOR_IGUAL, "(?:menor ou igual(?: a)?|no maximo|ate)",
        TipoCondicaoAlertaEnum.MAIOR, "(?:mais de|maior que|maior do que|acima de|ultrapassar|passar de)",
        TipoCondicaoAlertaEnum.MENOR, "(?:menos de|menor que|menor do que|abaixo de)",
        TipoCondicaoAlertaEnum.IGUAL, "(?:exatamente|(?<!ou )igual a|atingir|atinge|chegar a|chegue a|chegar em)");

    private ConferenciaAlerta() { }

    static String validar(String mensagem, EstadoConversa estado, String ticker, TipoCondicaoAlertaEnum condicao,
            BigDecimal alvo, BigDecimal maximo, String moeda) {
        var dados = new ConferenciaDadosConversa(mensagem);
        String original = dados.normalizada();
        if (Pattern.compile("\\b(?:nao (?:crie|criar|cadastre|cadastrar|configure)|sem (?:criar|cadastrar|alterar)|explique|exemplo)\\b")
                .matcher(original).find()) {
            return "Nenhum alerta foi criado. Para cadastrar, informe o ativo, a condição e os valores desejados.";
        }
        if (!Pattern.compile("\\b(?:alerta|avise|avisa|avisar|alerte|alertar|notifique|notificar|monitore|monitorar|acompanhe|acompanhar)\\b").matcher(original).find()) {
            return "Confirme o pedido de criar um alerta e informe a condição e os valores.";
        }
        if (!dados.literal(ticker) && (estado == null || !ticker.equalsIgnoreCase(estado.ticketMercado()))) {
            return "Informe o ticker do alerta; não vou substituir o ativo por um código não confirmado.";
        }
        if (condicao == null || alvo == null || !dados.numero(alvo) || (maximo != null && !dados.numero(maximo))) {
            return "Informe a condição e os valores do alerta; não vou preencher preços que você não informou.";
        }
        if (condicao == TipoCondicaoAlertaEnum.ENTRE) {
            var faixa = Pattern.compile("\\b(?:entre|faixa(?: de)?)" + VALOR + "\\s*(?:e|a|ate|-)" + VALOR)
                    .matcher(original);
            boolean confere = faixa.find() && igual(alvo, faixa.group(1)) && igual(maximo, faixa.group(2));
            if (!confere) {
                var minimo = Pattern.compile("\\bminimo\\s*(?:e|de|:)?" + VALOR).matcher(original);
                var limite = Pattern.compile("\\bmaximo\\s*(?:e|de|:)?" + VALOR).matcher(original);
                confere = minimo.find() && limite.find() && igual(alvo, minimo.group(1)) && igual(maximo, limite.group(1));
            }
            if (!confere) {
                return "Informe o mínimo e o máximo da faixa; vou preservar os limites e sua ordem.";
            }
        } else {
            Set<TipoCondicaoAlertaEnum> encontradas = new LinkedHashSet<>();
            boolean valorConfere = false;
            for (var comparador : COMPARADORES.entrySet()) {
                var matcher = Pattern.compile("\\b" + comparador.getValue() + VALOR).matcher(original);
                while (matcher.find()) {
                    encontradas.add(comparador.getKey());
                    if (comparador.getKey() == condicao && igual(alvo, matcher.group(1))) {
                        valorConfere = true;
                    }
                }
            }
            if (!valorConfere || encontradas.size() != 1 || original.matches(".*\\b(?:entre|faixa|minimo|maximo)\\b.*")
                    && !original.matches(".*\\bno (?:minimo|maximo)\\b.*")) {
                return "Informe uma condição de preço inequívoca; não vou trocar o comparador nem reduzir uma faixa a um único valor.";
            }
        }
        Set<String> moedas = new LinkedHashSet<>();
        if (original.contains("r$") || original.matches(".*\\b(?:brl|reais|real)\\b.*")) moedas.add("BRL");
        if (original.contains("us$") || original.matches(".*\\b(?:usd|dolares?|dolar)\\b.*")) moedas.add("USD");
        if (original.matches(".*\\b(?:eur|euros?)\\b.*")) moedas.add("EUR");
        if (original.matches(".*\\b(?:gbp|libras?)\\b.*")) moedas.add("GBP");
        if (moedas.size() > 1 || (!moedas.isEmpty() && (moeda == null || !moedas.contains(moeda.toUpperCase(java.util.Locale.ROOT))))) {
            // R$ e BRL podem ser omitidos pelo modelo apenas no padrão doméstico.
            if (!(moedas.equals(Set.of("BRL")) && moeda == null && ticker.matches("(?i)[A-Z]{4}[0-9]{1,2}F?"))) {
                return "Informe uma única moeda para o alerta; vou preservar a moeda solicitada.";
            }
        }
        if (moeda != null && moedas.isEmpty() && !ticker.matches("(?i)[A-Z]{4}[0-9]{1,2}F?")) {
            return "Informe a moeda do alerta explicitamente, por exemplo USD para dólares americanos.";
        }
        if (moeda != null && !moeda.equalsIgnoreCase("BRL") && !moedas.contains(moeda.toUpperCase(java.util.Locale.ROOT))) {
            return "Informe a moeda do alerta explicitamente, por exemplo USD para dólares americanos.";
        }
        return null;
    }

    public static Map<String, Object> argumentos(String mensagem, EstadoConversa estado) {
        String original = ConferenciaDadosConversa.normalizar(mensagem);
        Map<String, Object> args = new java.util.LinkedHashMap<>();
        var ticker = Pattern.compile("(?i)(?<![a-z0-9_.-])[a-z]{4}[0-9]{1,2}f?(?:\\.sa)?(?![a-z0-9_.-])").matcher(mensagem);
        if (ticker.find()) {
            args.put("ticket", ticker.group().toUpperCase(java.util.Locale.ROOT));
        } else {
            var estrangeiro = Pattern.compile("(?i)(?=\\b(?:para|de|do|da|avise|avisa|alerte|notifique|monitore|acompanhe|alerta)\\s+([a-z]{1,6}(?:[.\\-][a-z0-9]{1,5})?)\\b)").matcher(mensagem);
            while (estrangeiro.find()) {
                String codigo = estrangeiro.group(1).toUpperCase(java.util.Locale.ROOT);
                if (!codigo.matches("PARA|DE|DO|DA|QUANDO|ELA|ELE|ME|PRECO|VALOR|MINIMO|MAXIMO|ENTRE|ACIMA|ABAIXO|MAIOR|MENOR|IGUAL|FAIXA|UM|UMA|MEU|MINHA")) {
                    args.put("ticket", codigo);
                    break;
                }
            }
        }
        if (!args.containsKey("ticket") && estado != null && estado.ticketMercado() != null) {
            args.put("ticket", estado.ticketMercado());
        }
        if (original.matches(".*\\b(?:entre|faixa|minimo|maximo)\\b.*")
                && !original.matches(".*\\bno (?:minimo|maximo)\\b.*")) {
            args.put("condicao", "ENTRE");
            var faixa = Pattern.compile("\\b(?:entre|faixa(?: de)?)" + VALOR + "\\s*(?:e|a|ate|-)" + VALOR).matcher(original);
            if (faixa.find()) {
                args.put("precoAlvo", decimal(faixa.group(1)));
                args.put("precoMaximo", decimal(faixa.group(2)));
            } else {
                var minimo = Pattern.compile("\\bminimo\\s*(?:e|de|:)?" + VALOR).matcher(original);
                var maximo = Pattern.compile("\\bmaximo\\s*(?:e|de|:)?" + VALOR).matcher(original);
                if (minimo.find()) args.put("precoAlvo", decimal(minimo.group(1)));
                if (maximo.find()) args.put("precoMaximo", decimal(maximo.group(1)));
            }
        } else {
            var encontrados = new java.util.ArrayList<Map.Entry<TipoCondicaoAlertaEnum, BigDecimal>>();
            for (var comparador : COMPARADORES.entrySet()) {
                var match = Pattern.compile("\\b" + comparador.getValue() + VALOR).matcher(original);
                while (match.find()) encontrados.add(Map.entry(comparador.getKey(), decimal(match.group(1))));
            }
            if (encontrados.size() == 1) {
                args.put("condicao", encontrados.getFirst().getKey().name());
                args.put("precoAlvo", encontrados.getFirst().getValue());
            }
        }
        if (original.contains("us$") || original.matches(".*\\b(?:usd|dolares?|dolar)\\b.*")) args.put("moeda", "USD");
        else if (original.contains("r$") || original.matches(".*\\b(?:brl|reais|real)\\b.*")) args.put("moeda", "BRL");
        else if (original.matches(".*\\b(?:eur|euros?)\\b.*")) args.put("moeda", "EUR");
        else if (original.matches(".*\\b(?:gbp|libras?)\\b.*")) args.put("moeda", "GBP");
        return args;
    }

    private static BigDecimal decimal(String informado) {
        String numero = informado.contains(",") ? informado.replace(".", "").replace(',', '.')
            : informado.matches("\\d{1,3}(?:\\.\\d{3})+") ? informado.replace(".", "") : informado;
        return new BigDecimal(numero);
    }

    private static boolean igual(BigDecimal esperado, String informado) {
        if (esperado == null || informado == null) return false;
        String numero = informado.contains(",") ? informado.replace(".", "").replace(',', '.')
            : informado.matches("\\d{1,3}(?:\\.\\d{3})+") ? informado.replace(".", "") : informado;
        return esperado.compareTo(new BigDecimal(numero)) == 0;
    }
}
