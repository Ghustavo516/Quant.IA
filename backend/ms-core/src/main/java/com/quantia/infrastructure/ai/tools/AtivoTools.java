package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.ativo.CadastraAtivoUseCase;
import com.quantia.application.usecase.ativo.DeletaAtivoUseCase;
import com.quantia.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.quantia.domain.enums.IndexadorEnum;
import com.quantia.domain.enums.TipoRendaFixaEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.ai.approval.PendingOperationService;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Component
public class AtivoTools {

    private final CadastraAtivoUseCase cadastraAtivoUseCase;
    private final DeletaAtivoUseCase deletaAtivoUseCase;
    private final ConsultaCarteiraUseCase consultaCarteiraUseCase;
    private final PendingOperationService pendingOperationService;

    public AtivoTools(CadastraAtivoUseCase cadastraAtivoUseCase,
                      DeletaAtivoUseCase deletaAtivoUseCase,
                      ConsultaCarteiraUseCase consultaCarteiraUseCase,
                      PendingOperationService pendingOperationService) {
        this.cadastraAtivoUseCase = cadastraAtivoUseCase;
        this.deletaAtivoUseCase = deletaAtivoUseCase;
        this.consultaCarteiraUseCase = consultaCarteiraUseCase;
        this.pendingOperationService = pendingOperationService;
    }

    @Tool(name = "listarAtivosDaCarteira", description = """
            Lista os ativos cadastrados em uma carteira do usuário.
            Use para consultar a composição da carteira ou para identificar um ativo antes de removê-lo.
            """)
    public String listarAtivosCarteira(
            @ToolParam(description = "Nome exato da carteira, obtido da mensagem atual ou do contexto da conversa",
                    required = false) String nomeCarteira,
            ToolContext context) {
        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);
        CarteiraResolution resolution = resolveCarteira(nomeCarteira, telegramUserId);
        if (resolution.error() != null) {
            return resolution.error();
        }
        CarteiraDomain carteira = resolution.carteira();

        List<AtivoDomain> ativos = carteira.getAtivos();
        if (ativos == null || ativos.isEmpty()) {
            return String.format("A carteira %s não possui ativos cadastrados.", carteira.getNome());
        }

        return ativos.stream().map(this::descreverAtivo).reduce((a, b) -> a + "\n" + b).orElseThrow();
    }

    @Tool(name = "preparaAdicaoAtivoRendaVariavel", description = """
            Prepara a inclusão de um ativo de renda variável e solicita confirmação ao usuário.
            Escolha esta ferramenta quando identificar pelo contexto que o ativo é ação, FII, ETF ou cripto.
            Use a carteira mencionada anteriormente na conversa. Se não houver carteira inequívoca, pergunte ao usuário.
            Tipos aceitos: ACAO, FII, ETF e CRIPTO.
            """)
    public String cadastraAtivoCarteira(
            @ToolParam(description = "Nome do ativo") String nomeAtivo,
            @ToolParam(description = "Código ou ticker do ativo, por exemplo PETR4") String codigo,
            @ToolParam(description = "Tipo do ativo: ACAO, FII, ETF ou CRIPTO") TipoVariavelEnum tipo,
            @ToolParam(description = "Nome exato da carteira, obtido da mensagem atual ou do contexto da conversa",
                    required = false) String nomeCarteira,
            ToolContext context){

        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);
        String conversationId = ToolContextSupport.requireConversationId(context);

        if (nomeAtivo == null || nomeAtivo.isBlank()) {
            return "Você precisa informar o nome do ativo.";
        }
        if (codigo == null || codigo.isBlank()) {
            return "Você precisa informar o código ou ticker do ativo.";
        }
        if (tipo == null) {
            return "Você precisa informar o tipo do ativo.";
        }

        CarteiraResolution resolution = resolveCarteira(nomeCarteira, telegramUserId);
        if (resolution.error() != null) {
            return resolution.error();
        }
        CarteiraDomain carteiraDomain = resolution.carteira();

        String nomeNormalizado = nomeAtivo.trim();
        String codigoNormalizado = codigo.trim().toUpperCase(Locale.ROOT);
        return pendingOperationService.request(conversationId,
                String.format("Confirmar inclusão de %s (%s, %s) na carteira %s?",
                        nomeNormalizado, codigoNormalizado, tipo, carteiraDomain.getNome()),
                () -> {
                    AtivoVariavelDomain ativoDomain = new AtivoVariavelDomain();
                    ativoDomain.setNome(nomeNormalizado);
                    ativoDomain.setCodigo(codigoNormalizado);
                    ativoDomain.setTipoVariavelEnum(tipo);
                    ativoDomain.setCarteiraDomain(carteiraDomain);
                    AtivoDomain salvo = cadastraAtivoUseCase.cadastraAtivo(ativoDomain);
                    return String.format("Ativo %s (%s) adicionado à carteira %s com sucesso (id: %d).",
                            salvo.getNome(), codigoDoAtivo(salvo), carteiraDomain.getNome(), salvo.getId());
                });
    }

    @Tool(name = "preparaAdicaoAtivoRendaFixa", description = """
            Prepara a inclusão de um ativo de renda fixa e solicita confirmação ao usuário.
            Escolha esta ferramenta quando identificar pelo contexto um Tesouro, CDB, LCI, LCA ou debênture.
            Infira tipo e indexador apenas quando estiverem claros. Caso contrário, pergunte ao usuário.
            Use a carteira mencionada anteriormente na conversa. Se não houver carteira inequívoca, pergunte ao usuário.
            """)
    public String cadastraAtivoRendaFixa(
            @ToolParam(description = "Nome do ativo de renda fixa") String nomeAtivo,
            @ToolParam(description = "Tipo: TESOURO, CDB, LCI, LCA ou DEBENTURE") TipoRendaFixaEnum tipo,
            @ToolParam(description = "Indexador: PREFIXADO, CDI, IPCA ou SELIC") IndexadorEnum indexador,
            @ToolParam(description = "Taxa contratada, quando informada", required = false) BigDecimal taxaContratada,
            @ToolParam(description = "Vencimento no formato AAAA-MM-DD, quando informado", required = false) LocalDate dataVencimento,
            @ToolParam(description = "Nome exato da carteira, obtido da mensagem atual ou do contexto da conversa",
                    required = false) String nomeCarteira,
            ToolContext context) {
        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);
        String conversationId = ToolContextSupport.requireConversationId(context);
        if (nomeAtivo == null || nomeAtivo.isBlank()) {
            return "Você precisa informar o nome do ativo.";
        }
        if (tipo == null || indexador == null) {
            return "Você precisa informar o tipo e o indexador do ativo de renda fixa.";
        }
        CarteiraResolution resolution = resolveCarteira(nomeCarteira, telegramUserId);
        if (resolution.error() != null) {
            return resolution.error();
        }
        CarteiraDomain carteira = resolution.carteira();

        String nomeNormalizado = nomeAtivo.trim();
        return pendingOperationService.request(conversationId,
                String.format("Confirmar inclusão de %s (%s, %s) na carteira %s?",
                        nomeNormalizado, tipo, indexador, carteira.getNome()),
                () -> {
                    AtivoRendaFixaDomain ativo = new AtivoRendaFixaDomain();
                    ativo.setNome(nomeNormalizado);
                    ativo.setTipoRendaFixaEnum(tipo);
                    ativo.setIndexadorEnum(indexador);
                    ativo.setTaxaContratada(taxaContratada);
                    ativo.setDataVencimento(dataVencimento);
                    ativo.setCarteiraDomain(carteira);
                    AtivoDomain salvo = cadastraAtivoUseCase.cadastraAtivo(ativo);
                    return String.format("Ativo de renda fixa %s adicionado à carteira %s com sucesso (id: %d).",
                            salvo.getNome(), carteira.getNome(), salvo.getId());
                });
    }


    @Tool(name = "preparaRemocaoAtivo", description = """
            Prepara a remoção de um ativo de uma carteira e solicita confirmação ao usuário.
            Use o ativo e a carteira identificados no contexto; não invente valores ausentes ou ambíguos.
            """)
    public String removeAtivoCarteira(
            @ToolParam(description = "Nome ou ticker exato do ativo") String ativo,
            @ToolParam(description = "Nome exato da carteira, obtido da mensagem atual ou do contexto da conversa",
                    required = false) String nomeCarteira,
            ToolContext context){
        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);
        String conversationId = ToolContextSupport.requireConversationId(context);

        if(ativo == null || ativo.isBlank()){
            return "Você precisa informar qual ativo deseja remover.";
        }

        CarteiraResolution resolution = resolveCarteira(nomeCarteira, telegramUserId);
        if (resolution.error() != null) {
            return resolution.error();
        }
        CarteiraDomain carteiraDomain = resolution.carteira();

        List<AtivoDomain> ativos = carteiraDomain.getAtivos();
        if (ativos == null || ativos.isEmpty()) {
            return "Essa carteira não possui ativos cadastrados.";
        }

        String identificador = ativo.trim();
        List<AtivoDomain> encontrados = ativos.stream()
                .filter(item -> corresponde(item, identificador))
                .toList();

        if (encontrados.isEmpty()) {
            return String.format("Não encontrei o ativo %s na carteira %s.", identificador, carteiraDomain.getNome());
        }
        if (encontrados.size() > 1) {
            return "Encontrei mais de um ativo com esse identificador; informe o ticker exato.";
        }

        AtivoDomain encontrado = encontrados.getFirst();
        if (encontrado.getId() == null) {
            throw new IllegalStateException("O ativo encontrado não possui identificador");
        }

        return pendingOperationService.request(conversationId,
                String.format("Confirmar remoção do ativo %s da carteira %s?",
                        encontrado.getNome(), carteiraDomain.getNome()),
                () -> {
                    deletaAtivoUseCase.deletaTicket(encontrado.getId());
                    return String.format("Ativo %s removido da carteira %s.",
                            encontrado.getNome(), carteiraDomain.getNome());
                });
    }


    private CarteiraResolution resolveCarteira(String nomeCarteira, Long telegramUserId) {
        if (nomeCarteira == null || nomeCarteira.isBlank()) {
            return new CarteiraResolution(null,
                    "Não foi possível identificar a carteira na conversa. Pergunte ao usuário qual carteira deve ser usada.");
        }

        CarteiraDomain carteira = consultaCarteiraUseCase
                .consultaCarteiraByNomeETelegramUser(nomeCarteira.trim(), telegramUserId);
        return carteira == null
                ? new CarteiraResolution(null, "Não encontrei essa carteira para o usuário atual.")
                : new CarteiraResolution(carteira, null);
    }

    private boolean corresponde(AtivoDomain ativo, String identificador) {
        if (ativo == null) {
            return false;
        }
        boolean mesmoNome = ativo.getNome() != null && ativo.getNome().equalsIgnoreCase(identificador);
        boolean mesmoCodigo = ativo instanceof AtivoVariavelDomain variavel
                && variavel.getCodigo() != null
                && variavel.getCodigo().equalsIgnoreCase(identificador);
        return mesmoNome || mesmoCodigo;
    }

    private String descreverAtivo(AtivoDomain ativo) {
        return String.format("%s (%s, categoria: %s, id: %d)", ativo.getNome(), codigoDoAtivo(ativo),
                ativo.getCategoriaEnum(), ativo.getId());
    }

    private String codigoDoAtivo(AtivoDomain ativo) {
        if (ativo instanceof AtivoVariavelDomain variavel && variavel.getCodigo() != null) {
            return variavel.getCodigo();
        }
        return "sem ticker";
    }

    private record CarteiraResolution(CarteiraDomain carteira, String error) {
    }
}
