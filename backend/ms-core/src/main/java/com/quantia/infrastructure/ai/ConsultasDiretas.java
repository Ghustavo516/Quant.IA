package com.quantia.infrastructure.ai;

import com.quantia.infrastructure.ai.tools.AlertaUsuarioTools;
import com.quantia.infrastructure.ai.tools.CarteiraUsuarioTools;
import com.quantia.infrastructure.ai.tools.CotacaoMercadoTools;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Consultas explícitas não precisam de geração de texto para acessar dados atuais.
 */
@Component
public class ConsultasDiretas {
    private final CarteiraUsuarioTools carteiras;

    private final AlertaUsuarioTools alertas;

    private final CotacaoMercadoTools cotacoes;

    public ConsultasDiretas(CarteiraUsuarioTools carteiras, AlertaUsuarioTools alertas, CotacaoMercadoTools cotacoes) {
        this.carteiras = carteiras;
        this.alertas = alertas;
        this.cotacoes = cotacoes;
    }

    public void encerrarCotacao(String conversationId) {
        cotacoes.limpar(new ToolContext(Map.of("conversationId", conversationId)));
    }

    public Optional<String> executar(Long usuarioId, String mensagem) {
        return executar(usuarioId, mensagem, "usuario:" + usuarioId);
    }

    public Optional<String> executar(Long usuarioId, String mensagem, String conversationId) {
        return executar(usuarioId, mensagem, conversationId, null);
    }

    public Optional<String> executar(Long usuarioId, String mensagem, String conversationId, EstadoConversa estado) {
        if (mensagem == null) {
            return Optional.empty();
        }
        String texto = Normalizer.normalize(mensagem, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT).strip().replaceAll("[?.!]+$", "").strip();
        var valores = new HashMap<String, Object>(Map.of("usuarioId", usuarioId, "mensagemUsuario", mensagem, "conversationId", conversationId));
        if (estado != null) {
            valores.put("estadoConversa", estado);
        }
        var contexto = new ToolContext(valores);
        if (texto.matches("(?:quais sao as |liste |mostre |listar )?minhas carteiras")) {
            return Optional.of(carteiras.listar(contexto));
        }
        if (texto.matches("(?:quais sao os |liste |mostre |listar )?meus alertas")) {
            return Optional.of(alertas.listar(contexto));
        }
        var carteira = Pattern.compile("(?:mostre|consulte) (?:a |minha )?carteira (?:de )?id ([1-9][0-9]{0,17})").matcher(texto);
        if (carteira.matches()) {
            return Optional.of(carteiras.consultar(Long.valueOf(carteira.group(1)), contexto));
        }
        var cancelarAlerta = Pattern.compile("(?:cancele|cancelar) (?:meu |o )?alerta (?:de )?id ([1-9][0-9]{0,17})")
                .matcher(texto);
        if (cancelarAlerta.matches()) {
            return Optional.of(alertas.cancelar(Long.valueOf(cancelarAlerta.group(1)), contexto));
        }
        if (texto.matches(".*\\b(?:crie|criar|cria|cancele|cancelar)\\b.*\\balerta\\b.*")) {
            return Optional.empty();
        }
        var cotacao = Pattern.compile("(?:qual (?:e )?a |consulte (?:a )?)?cotacao (?:de |da )?([a-z]{4}[0-9]{1,2}f?)(?: hoje| agora)?").matcher(texto);
        if (cotacao.matches()) {
            return Optional.of(cotacoes.consultarComContexto(cotacao.group(1).toUpperCase(Locale.ROOT), contexto));
        }
        var tickerEmPergunta = Pattern.compile("(?i)(?<![a-z0-9])([a-z]{4}[0-9]{1,2}f?)(?![a-z0-9])")
                .matcher(mensagem);
        if (tickerEmPergunta.find() && texto.matches(".*\\b(preco|valor|cotacao|fechou|fechamento|fechar|quanto)\\b.*")) {
            return Optional.of(cotacoes.consultarComContexto(
                    tickerEmPergunta.group(1).toUpperCase(Locale.ROOT), contexto));
        }
        var nome = CotacaoMercadoTools.nomeNaPergunta(mensagem);
        if (nome.isPresent() && texto.matches("^(qual|consulte|cotacao|preco|valor|quanto)\\b.*")) {
            return Optional.of(cotacoes.consultarComContexto(nome.get(), contexto));
        }
        var continuacao = cotacoes.continuar(mensagem, contexto);
        if (continuacao.isPresent()) {
            return continuacao;
        }
        if (CotacaoMercadoTools.perguntaDeAcompanhamento(mensagem)) {
            return Optional.of("De qual empresa ou ticker você quer saber a cotação?");
        }
        return Optional.empty();
    }
}
