package com.quantia.infrastructure.ai;

import com.quantia.application.enums.PendenciaConversaEnum;
import com.quantia.application.model.EstadoConversa;
import com.quantia.entrypoint.ai.tools.AtivoMercadoTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Pedidos de carteira reconhecidos são convertidos em argumentos literais e passam pelas mesmas ferramentas. */
@Component
public class CarteirasConversa {
    private static final String NUMERO = "[-+]?\\d+(?:[.,]\\d+)*";
    private static final Pattern ID = Pattern.compile("\\b(?:carteira(?: de)?(?: id)?|id)\\s*[:#]?\\s*([-+]?\\d+(?:[.,]\\d+)*)\\b");
    private static final Pattern TICKER_B3 = Pattern.compile("(?i)(?<![a-z0-9])[a-z]{4}\\d{1,2}f?(?![a-z0-9])");
    private static final Pattern TICKER_EXTERIOR = Pattern.compile("\\b[A-Z]{2,6}(?:[.\\-][A-Z0-9]{1,5})?\\b");
    private static final Pattern CONCEITO = Pattern.compile("(?:^|[.!?]\\s*)como\\b|\\b(?:explique|exemplo|hipotetic\\w*|simul\\w*|devo|vale a pena|o que significa)\\b|\\b(?:saber|entender|aprender) como\\b");
    private static final Pattern NEGACAO = Pattern.compile("\\b(?:nao|nunca|jamais|sem)\\s+(?:\\w+\\s+){0,3}(?:cri\\w*|registr\\w*|compr\\w*|vend\\w*|cadastr\\w*|renome\\w*|exclu\\w*|apag\\w*|remov\\w*)\\b");
    private final Map<String, ToolCallback> callbacks;
    private final ObjectMapper mapper;

    public CarteirasConversa(CarteiraUsuarioTools carteiras, AtivoMercadoTools ativos, ObjectMapper mapper) {
        this.mapper = mapper;
        this.callbacks = Arrays.stream(ToolCallbacks.from(carteiras, ativos)).map(RegistroFerramentas::verificar)
                .collect(Collectors.toUnmodifiableMap(t -> t.getToolDefinition().name(), t -> t));
    }

    public Optional<String> responder(String mensagem, EstadoConversa estado, ToolContext contexto) {
        String normal = normalizar(mensagem);
        if (CONCEITO.matcher(normal).find() || NEGACAO.matcher(normal).find()) {
            return Optional.empty();
        }
        if (normal.matches(".*\\b(?:alertas?|avise|cotacao|cotacoes|sobre)\\b.*")) {
            return Optional.empty();
        }
        if (normal.matches(".*\\b(?:e|depois)\\s+(?:crie|registre|cadastre|renomeie|exclua)\\b.*")) {
            return Optional.empty();
        }
        String ticker = ticker(mensagem);
        Long id = id(normal);
        if (ID.matcher(normal).find() && id == null) {
            return Optional.of("O ID da carteira é inválido. Informe um número inteiro positivo dentro do limite permitido.");
        }
        String nomeCarteira = nomeCarteira(mensagem);
        if (normal.matches(".*\\b(?:cadastre|cadastrar|cadastra)\\b.*")) {
            String nome = grupo(mensagem, "(?iu)\\b(?:com\\s+)?nome\\s+(.+?)(?:\\s+(?:e\\s+)?(?:tipo|como)\\s+|$)");
            if (nome == null && ticker != null) {
                nome = grupo(mensagem, "(?iu)\\b" + Pattern.quote(ticker)
                        + "\\s*,\\s*(.+?)\\s*,\\s*(?:como|tipo)\\s+");
            }
            String tipo = grupo(normal, "\\b(?:tipo|como)\\s+(acao|acoes|fii|etf|cripto)\\b");
            return executar("cadastrarAtivoMercado", args("ticket", ticker, "nome", limparNome(nome),
                "tipo", "acoes".equals(tipo) ? "ACAO" : tipo == null ? null : tipo.toUpperCase(Locale.ROOT)), contexto);
        }
        if (normal.contains("carteira") && normal.matches(".*\\b(?:renomeie|renomear|renomeia|mude|altere|troque)\\b.*")) {
            String nome = limparNome(grupo(mensagem, "(?iu)\\bpara\\s+(.+)$"));
            return executar("renomearMinhaCarteira", args("carteiraId", id == null ? estado.carteiraId() : id,
                "nome", nome), contexto);
        }
        if (normal.contains("carteira") && normal.matches(".*\\b(?:exclua|excluir|apague|apagar|delete|remova|remover)\\b.*")) {
            return executar("excluirMinhaCarteira", args("carteiraId", id == null ? estado.carteiraId() : id), contexto);
        }
        if (normal.contains("carteira") && normal.matches(".*\\b(?:crie|criar|cria|abra|abrir)\\b.*")) {
            String nome = grupo(mensagem, "(?iu)\\b(?:chamad[ao]|com\\s+nome|de\\s+nome)\\s+(.+)$");
            if (nome == null && nomeCarteira != null && !normalizar(nomeCarteira).matches("(?:para mim|por favor|uma|nova)")) {
                nome = nomeCarteira;
            }
            return executar("criarCarteira", args("nome", limparNome(nome)), contexto);
        }
        if (normal.contains("carteira") && normal.matches(".*\\b(?:historico|lancamentos|compras|vendas)\\b.*")
                && normal.matches(".*\\b(?:mostre|consultar|consulte|listar|liste|qual|quais|historico)\\b.*")) {
            return executar("consultarHistoricoLancamentos", args("carteiraId", id, "nomeCarteira", nomeCarteira,
                "ticket", ticker, "pagina", inteiro(grupo(normal, "\\bpagina\\s+(\\d+)")),
                "tamanho", inteiro(grupo(normal, "\\b(?:tamanho|limite)\\s+(\\d+)"))), contexto);
        }
        boolean pedidoOperacao = normal.matches(".*\\b(?:registre|registrar|registra|comprei|vendi|adicione|adicionar|coloque|colocar|lance|lancar)\\b.*");
        boolean continuacao = estado.pendente() == PendenciaConversaEnum.LANCAMENTO && continuacao(normal, mensagem);
        if (pedidoOperacao || continuacao) {
            String tipo = normal.matches(".*\\b(?:venda|vender|vendi|saida)\\b.*") ? "SAIDA"
                : normal.matches(".*\\b(?:compra|comprar|comprei|entrada|adicione|adicionar|coloque|colocar)\\b.*") ? "ENTRADA" : null;
            Integer quantidade = quantidade(normal, ticker);
            BigDecimal preco = preco(normal);
            if (normal.matches(NUMERO + "[.!?]?")) {
                if (estado.quantidade() == null && estado.preco() != null) {
                    quantidade = inteiro(normal.replaceFirst("[.!?]$", ""));
                } else if (estado.preco() == null && estado.quantidade() != null) {
                    preco = decimal(normal.replaceFirst("[.!?]$", ""));
                }
            }
            if (continuacao && id == null && nomeCarteira == null && normal.matches("[a-z][a-z -]{0,80}")
                    && !normal.matches(".*\\b(?:hoje|ontem|anteontem|compra|venda)\\b.*")) {
                nomeCarteira = mensagem.strip();
            }
            String data = grupo(mensagem, "(?iu)\\b(\\d{4}-\\d{2}-\\d{2}"
                + "(?:T\\d{2}:\\d{2}(?::\\d{2}(?:\\.\\d{1,9})?)?(?:Z|[+-]\\d{2}:\\d{2})?)?"
                + "|\\d{2}/\\d{2}/\\d{4}|anteontem|ontem|hoje)\\b");
            return executar("registrarLancamentoCarteira", args("carteiraId", id, "nomeCarteira", nomeCarteira,
                "ticket", ticker, "tipo", tipo, "quantidade", quantidade, "precoUnitario", preco, "data", data), contexto);
        }
        if (normal.contains("carteira") && normal.matches(".*\\b(?:liste|listar|quais|minhas carteiras)\\b.*")) {
            return executar("listarMinhasCarteiras", args(), contexto);
        }
        if (normal.contains("carteira") && normal.matches(".*\\b(?:mostre|mostrar|consulte|consultar|posicao|posicoes|saldo|qual)\\b.*")) {
            return executar("consultarMinhaCarteira", args("carteiraId", id, "nomeCarteira", nomeCarteira), contexto);
        }
        if (estado.pendente() == PendenciaConversaEnum.NOME_CARTEIRA && continuacao(normal, mensagem)) {
            return executar("criarCarteira", args("nome", limparNome(mensagem)), contexto);
        }
        return Optional.empty();
    }

    private Optional<String> executar(String nome, Map<String, Object> argumentos, ToolContext contexto) {
        return Optional.of(callbacks.get(nome).call(mapper.writeValueAsString(argumentos), contexto));
    }

    private static Map<String, Object> args(Object... campos) {
        var resultado = new LinkedHashMap<String, Object>();
        for (int i = 0; i < campos.length; i += 2) {
            resultado.put((String) campos[i], campos[i + 1]);
        }
        return resultado;
    }

    private static boolean continuacao(String normal, String original) {
        return !normal.matches(".*\\b(?:oi|ola|obrigado|obrigada|saber|google|empresa|ajuda|cancelar|pare)\\b.*")
                && !original.contains("?") && !normal.matches(".*\\b(?:quero saber|me fale|me explique|o que)\\b.*");
    }

    private static Long id(String texto) {
        String valor = grupo(texto, ID.pattern());
        try {
            Long resultado = valor == null ? null : Long.valueOf(valor);
            return resultado != null && resultado > 0 ? resultado : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String ticker(String texto) {
        var brasileiro = TICKER_B3.matcher(texto);
        if (brasileiro.find()) {
            return brasileiro.group().toUpperCase(Locale.ROOT);
        }
        var exterior = TICKER_EXTERIOR.matcher(texto);
        while (exterior.find()) {
            String candidato = exterior.group();
            if (!candidato.matches("ID|BRL|USD|ACAO|FII|ETF|CRIPTO|ENTRADA|SAIDA|REGISTRE|COMPRA|VENDA|NOME|TIPO|TESTE")) {
                return candidato;
            }
        }
        return null;
    }

    private static String nomeCarteira(String mensagem) {
        String nome = grupo(mensagem, "(?iu)\\bcarteira\\s+(?:(?:chamada|com nome)\\s+)?([^.!?;]+)");
        if (nome == null || normalizar(nome).matches("(?:de )?(?:id )?\\d+.*|de id.*|para mim.*|por favor.*|e\\s+.*")) {
            return null;
        }
        return limparNome(nome);
    }

    private static String limparNome(String nome) {
        if (nome == null) {
            return null;
        }
        return nome.replaceFirst("(?iu)\\s+(?:para mim|por favor)[.!? ]*$", "")
                .replaceAll("^[\\s\"'“”]+|[\\s\"'“”.!?]+$", "").strip();
    }

    private static Integer quantidade(String texto, String ticker) {
        String valor = grupo(texto, "\\b(?:compra de|venda de|comprei|vendi|foram|quantidade|adicione|coloque)\\s+(" + NUMERO + ")");
        if (valor == null) {
            String alvo = "unidades?|acoes|cotas?|papeis" + (ticker == null ? "" : "|" + Pattern.quote(normalizar(ticker)));
            valor = grupo(texto, "(?<![a-z0-9])(" + NUMERO + ")\\s+(?:" + alvo + ")\\b");
        }
        return inteiro(valor);
    }

    private static BigDecimal preco(String texto) {
        String valor = grupo(texto, "(?:r\\$\\s*|\\b(?:por|a|preco(?: unitario)?(?: de)?)\\s+(?:r\\$\\s*)?)(" + NUMERO + ")");
        if (valor == null) {
            valor = grupo(texto, "(" + NUMERO + ")\\s+(?:reais|cada|por unidade)\\b");
        }
        return decimal(valor);
    }

    private static Integer inteiro(String valor) {
        try {
            BigDecimal numero = decimal(valor);
            return numero == null ? null : numero.intValueExact();
        } catch (ArithmeticException exception) {
            return null;
        }
    }

    private static BigDecimal decimal(String valor) {
        if (valor == null) {
            return null;
        }
        try {
            if (valor.contains(",") && valor.contains(".")) {
                valor = valor.lastIndexOf(',') > valor.lastIndexOf('.') ? valor.replace(".", "").replace(',', '.')
                    : valor.replace(",", "");
            } else if (valor.contains(",")) {
                valor = valor.replace(',', '.');
            } else if (valor.matches("[-+]?\\d{1,3}(?:\\.\\d{3})+")) {
                valor = valor.replace(".", "");
            }
            return new BigDecimal(valor);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String grupo(String texto, String regex) {
        var matcher = Pattern.compile(regex).matcher(texto);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
