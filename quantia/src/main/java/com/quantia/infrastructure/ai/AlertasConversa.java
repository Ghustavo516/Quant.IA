package com.quantia.infrastructure.ai;

import com.quantia.application.model.EstadoConversa;
import com.quantia.entrypoint.ai.tools.AlertaUsuarioTools;
import com.quantia.entrypoint.ai.tools.ConferenciaAlerta;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/** Encaminha comandos explícitos de alerta às mesmas ferramentas verificadas usadas pela IA. */
@Component
public class AlertasConversa {
    private final Map<String, ToolCallback> callbacks;
    private final ObjectMapper mapper;

    public AlertasConversa(AlertaUsuarioTools ferramentas, ObjectMapper mapper) {
        this.mapper = mapper;
        this.callbacks = Arrays.stream(ToolCallbacks.from(ferramentas)).map(RegistroFerramentas::verificar)
                .collect(java.util.stream.Collectors.toMap(t -> t.getToolDefinition().name(), t -> t));
    }

    public Optional<String> responder(String mensagem, EstadoConversa estado, ToolContext contexto) {
        String texto = Normalizer.normalize(mensagem.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("\\s+", " ");
        if (!texto.matches(".*\\b(?:alertas?|avise|avisar|avisa|alerte|alertar|notifique|notificar|monitore|monitorar|acompanhe|acompanhar)\\b.*")
                || texto.matches(".*\\b(?:nao (?:crie|criar|cria|quero|avise|me avise|cancele|cancelar)|nunca|jamais|sem (?:criar|alterar|cadastrar)|explique|explicar|exemplo|como|hipotetic\\w*|simul\\w*)\\b.*")) {
            return Optional.empty();
        }
        if (texto.matches(".*\\b(?:cancele|cancelar|desative|desativar|remova|remover|exclua|excluir|pare)\\b.*")) {
            var id = Pattern.compile("\\b(?:id|alerta(?: de)?(?: id)?)\\s*:?\\s*(\\d+)\\b").matcher(texto);
            if (!id.find()) return Optional.of("Informe o ID do alerta que você quer cancelar.");
            try {
                return chamar("cancelarMeuAlerta", Map.of("alertaId", Long.parseLong(id.group(1))), contexto);
            } catch (NumberFormatException exception) {
                return Optional.of("Informe um ID de alerta válido.");
            }
        }
        if (texto.matches(".*\\b(?:liste|listar|mostre|mostrar|ver|veja|consultar|quais)\\b.*")
                && !texto.matches(".*\\b(?:crie|criar|cria|avise|avisa|notifique)\\b.*")) {
            return chamar("listarMeusAlertas", Map.of(), contexto);
        }
        if (texto.matches(".*\\b(?:crie|criar|cria|avise|avisar|avisa|alerte|alertar|notifique|notificar|monitore|monitorar|acompanhe|acompanhar)\\b.*")
                || texto.matches(".*\\bquero (?:um )?alerta\\b.*")) {
            return chamar("criarAlertaPreco", ConferenciaAlerta.argumentos(mensagem, estado), contexto);
        }
        return Optional.empty();
    }

    private Optional<String> chamar(String nome, Map<String, Object> args, ToolContext contexto) {
        return Optional.of(callbacks.get(nome).call(mapper.writeValueAsString(args), contexto));
    }
}
