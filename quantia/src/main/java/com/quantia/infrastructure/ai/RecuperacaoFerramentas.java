package com.quantia.infrastructure.ai;

import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import com.quantia.entrypoint.ai.tools.AtivoMercadoTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Normaliza somente envelopes completos de chamada; as mesmas validações das ferramentas continuam obrigatórias. */
@Component
public class RecuperacaoFerramentas {
    private static final Logger log = LoggerFactory.getLogger(RecuperacaoFerramentas.class);
    private final ObjectMapper mapper;
    private final Map<String, ToolCallback> ferramentas;

    public RecuperacaoFerramentas(ObjectMapper mapper, AtivoMercadoTools ativos, CarteiraUsuarioTools carteiras,
            AlertaUsuarioTools alertas, CotacaoMercadoTools cotacoes) {
        this.mapper = mapper;
        this.ferramentas = Arrays.stream(ToolCallbacks.from(ativos, carteiras, alertas, cotacoes))
                .map(RegistroFerramentas::verificar)
                .collect(Collectors.toUnmodifiableMap(t -> t.getToolDefinition().name(), Function.identity()));
    }

    public Optional<String> recuperar(String resposta, ToolContext contexto) {
        if (resposta == null || contexto == null
                || !(contexto.getContext().get("mensagemOriginal") instanceof String original)
                || original.isBlank()
                || !(contexto.getContext().get("registroFerramentas") instanceof RegistroFerramentas)) {
            return Optional.empty();
        }
        String texto = resposta.strip();
        if (texto.startsWith("```json\n") && texto.endsWith("\n```")) {
            texto = texto.substring(8, texto.length() - 4).strip();
        }
        if (texto.startsWith("<tool_call>") && texto.endsWith("</tool_call>")) {
            texto = texto.substring(11, texto.length() - 12).strip();
        }
        if (!texto.startsWith("{") || !texto.endsWith("}") || texto.length() > 8000) {
            return Optional.empty();
        }
        JsonNode envelope;
        try {
            envelope = mapper.reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .with(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY).readTree(texto);
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
        if (!envelope.isObject() || envelope.size() != 2 || !envelope.path("name").isString()
                || !envelope.path("arguments").isObject()) {
            return Optional.empty();
        }
        ToolCallback ferramenta = ferramentas.get(envelope.path("name").asText());
        if (ferramenta == null || !argumentosValidos(ferramenta, envelope.path("arguments"))) {
            return Optional.empty();
        }
        log.info("Normalizando envelope de ferramenta não reconhecido pelo modelo: {}", ferramenta.getToolDefinition().name());
        return Optional.of(ferramenta.call(envelope.path("arguments").toString(), contexto));
    }

    private boolean argumentosValidos(ToolCallback ferramenta, JsonNode argumentos) {
        JsonNode schema;
        try {
            schema = mapper.readTree(ferramenta.getToolDefinition().inputSchema());
        } catch (RuntimeException exception) {
            return false;
        }
        JsonNode propriedades = schema.path("properties");
        for (String obrigatorio : schema.path("required").isArray()
                ? schema.path("required").valueStream().map(JsonNode::asText).toList() : java.util.List.<String>of()) {
            if (!argumentos.has(obrigatorio)) {
                return false;
            }
        }
        for (var entrada : argumentos.properties()) {
            if (!propriedades.has(entrada.getKey())) {
                return false;
            }
            JsonNode valor = entrada.getValue();
            if (valor.isNull()) {
                continue;
            }
            JsonNode definicao = propriedades.path(entrada.getKey());
            String tipo = definicao.path("type").asText("");
            boolean compativel = switch (tipo) {
                case "string" -> valor.isString();
                case "integer" -> valor.isIntegralNumber();
                case "number" -> valor.isNumber();
                case "boolean" -> valor.isBoolean();
                case "object" -> valor.isObject();
                case "array" -> valor.isArray();
                default -> true;
            };
            if (!compativel || definicao.path("enum").isArray()
                    && definicao.path("enum").valueStream().noneMatch(valor::equals)) {
                return false;
            }
        }
        return true;
    }
}
