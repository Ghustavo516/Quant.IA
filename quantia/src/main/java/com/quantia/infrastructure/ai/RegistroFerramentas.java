package com.quantia.infrastructure.ai;

import com.quantia.application.enums.PendenciaConversaEnum;
import com.quantia.application.model.EstadoConversa;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Evidência por mensagem; o texto do modelo não comprova execução de uma ferramenta. */
public final class RegistroFerramentas {
    private static final Map<String, String> ACOES = Map.of(
        "criarCarteira", "crie|criar|cria|criem|abra|abrir|nova carteira|quero (?:uma )?carteira",
        "renomearMinhaCarteira", "renomeie|renomear|renomeia|(?:mude|mudar|altere|alterar|troque|trocar) (?:o )?nome",
        "excluirMinhaCarteira", "exclua|excluir|exclui|apague|apagar|delete|deletar|remova|remover",
        "registrarLancamentoCarteira", "registre|registrar|registra|comprei|vendi|comprar|vender|adicione|adicionar|coloque|colocar|lance|lancar",
        "cadastrarAtivoMercado", "cadastre|cadastrar|cadastra",
        "criarAlertaPreco", "crie|criar|cria|avise|avisar|avisa|alerte|alertar|notifique|notificar|monitore|monitorar|acompanhe|acompanhar|quero (?:um )?alerta",
        "cancelarMeuAlerta", "cancele|cancelar|cancela|desative|desativar|remova|remover|exclua|excluir|pare");
    private static final Pattern CONCEITUAL = Pattern.compile(
        "(?:^|[.!?;]\\s*)como\\b|\\b(?:saber|entender|aprender) como\\b"
            + "|\\b(?:explique|explicar|exemplo|hipotetic\\w*|simul\\w*|o que significa|o que acontece)\\b"
            + "|\\b(?:devo|vale a pena|e bom|e melhor|recomenda|recomendaria)\\b"
            + "|\\bse (?:eu|voce|alguem)\\b");
    private static final Pattern NEGACAO = Pattern.compile("\\b(?:nao|nunca|jamais|sem)\\b");
    private static final Pattern SAUDACAO = Pattern.compile(
        "^(?:oi|ola|bom dia|boa tarde|boa noite|obrigad[oa]|tudo bem|esta acordado)[!?., ]*$");

    private int execucoes;

    public synchronized boolean executou() {
        return execucoes > 0;
    }

    private synchronized void registrar() {
        execucoes++;
    }

    public static ToolCallback verificar(ToolCallback delegado) {
        return new ToolCallback() {
            @Override
            public ToolDefinition getToolDefinition() {
                return delegado.getToolDefinition();
            }

            @Override
            public ToolMetadata getToolMetadata() {
                return delegado.getToolMetadata();
            }

            @Override
            public String call(String entrada) {
                return delegado.call(entrada);
            }

            @Override
            public String call(String entrada, ToolContext contexto) {
                if (bloqueada(delegado.getToolDefinition().name(), contexto)) {
                    return "Esse pedido não autoriza uma alteração. Envie uma instrução afirmativa para alterar dados.";
                }
                String resultado = delegado.call(entrada, contexto);
                if (contexto != null && contexto.getContext().get("registroFerramentas") instanceof RegistroFerramentas registro) {
                    registro.registrar();
                }
                return resultado;
            }
        };
    }

    private static boolean bloqueada(String ferramenta, ToolContext contexto) {
        String acoes = ACOES.get(ferramenta);
        if (acoes == null || contexto == null
                || !(contexto.getContext().get("mensagemOriginal") instanceof String original)) {
            return false;
        }
        String mensagem = Normalizer.normalize(original.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        Pattern acao = Pattern.compile("\\b(?:" + acoes + ")\\b");
        boolean pedidoAfirmativo = false;
        boolean conceitual = CONCEITUAL.matcher(mensagem).find();
        for (String trecho : mensagem.split("[,;.!?\\n]|\\b(?:mas|porem|e sim)\\b")) {
            if (!acao.matcher(trecho).find()) {
                continue;
            }
            if (NEGACAO.matcher(trecho).find() || CONCEITUAL.matcher(trecho).find()) {
                return true;
            }
            pedidoAfirmativo = true;
        }
        boolean alvoCompativel = switch (ferramenta) {
            case "criarCarteira", "renomearMinhaCarteira", "excluirMinhaCarteira" ->
                mensagem.matches("(?s).*\\bcarteiras?\\b.*");
            case "criarAlertaPreco" -> mensagem.matches("(?s).*\\b(?:alertas?|avise|avisar|avisa|alerte|alertar|"
                + "notifique|notificar|monitore|monitorar|acompanhe|acompanhar)\\b.*");
            case "cancelarMeuAlerta" -> mensagem.matches("(?s).*\\balertas?\\b.*");
            default -> true;
        };
        if (pedidoAfirmativo && !conceitual && alvoCompativel) {
            return false;
        }
        if (pedidoAfirmativo && !alvoCompativel) {
            return true;
        }
        if (conceitual || NEGACAO.matcher(mensagem).find() || SAUDACAO.matcher(mensagem).matches()) {
            return true;
        }
        if (contexto.getContext().get("estadoConversa") instanceof EstadoConversa estado) {
            return !("criarCarteira".equals(ferramenta) && estado.pendente() == PendenciaConversaEnum.NOME_CARTEIRA
                    || "registrarLancamentoCarteira".equals(ferramenta)
                        && estado.pendente() == PendenciaConversaEnum.LANCAMENTO);
        }
        return true;
    }
}
