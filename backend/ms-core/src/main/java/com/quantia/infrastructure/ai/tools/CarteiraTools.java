package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.carteira.CadastraCarteiraUseCase;
import com.quantia.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.quantia.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.quantia.application.usecase.carteira.EncerraCarteiraUseCase;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.ai.approval.PendingOperationService;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Disponibiliza as operações que a IA pode solicitar, delegando a execução pra os casos de uso
 *
 * Obs: Não tem necessidade de criar um tool para cada caso de uso, o tools serve para disponibilizar um capacidade para a IA
 * */

@Component
public class CarteiraTools {

    private final ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase;
    private final ConsultaCarteiraUseCase consultaCarteiraUseCase;
    private final CadastraCarteiraUseCase cadastraCarteiraUseCase;
    private final EncerraCarteiraUseCase encerraCarteiraUseCase;
    private final PendingOperationService pendingOperationService;

    public CarteiraTools(ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase,
                         CadastraCarteiraUseCase cadastraCarteiraUseCase,
                         ConsultaCarteiraUseCase consultaCarteiraUseCase,
                         EncerraCarteiraUseCase encerraCarteiraUseCase,
                         PendingOperationService pendingOperationService) {
        this.consultaAllCarteirasUseCase = consultaAllCarteirasUseCase;
        this.cadastraCarteiraUseCase = cadastraCarteiraUseCase;
        this.consultaCarteiraUseCase = consultaCarteiraUseCase;
        this.encerraCarteiraUseCase = encerraCarteiraUseCase;
        this.pendingOperationService = pendingOperationService;
    }

    @Tool(name = "listarCarteiras", description = """
            Consulta todas as carteiras de investimentos do usuário.
            Utilize quando o usuário perguntar quais carteiras possui ou solicitar uma listagem de todas as suas carteiras.
            """)
    public String getAllCarteiras(ToolContext context){
        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);

        List<CarteiraDomain> carteiras = consultaAllCarteirasUseCase
                .consultaAllCarteirasByTelegramUser(telegramUserId);

        if(!carteiras.isEmpty()){
            return carteiras.stream()
                    .map(carteira -> String.format("%s (id: %d)", carteira.getNome(), carteira.getId()))
                    .collect(Collectors.joining("\n"));
        }
        return "Você não possui nenhuma carteira cadastrada.";
    }


    @Tool(name = "obtemCarteira", description = """
            Consulta a carteira de investimento do usuario.
            Utilize quando o usuario perguntar ou solicitar sobre uma carteira especifica que ele tem cadastrada. 
            
            Caso o nome não seja informado, solicite essa informação antes de executar. 
            """)
    public String getCarteira(
            @ToolParam(description = "Nome exato da carteira") String nome,
            ToolContext context){
        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);

        if (nome == null || nome.isBlank()) {
            return "Informe o nome da carteira.";
        }

        CarteiraDomain carteira = consultaCarteiraUseCase
                .consultaCarteiraByNomeETelegramUser(nome.trim(), telegramUserId);

        if(carteira == null) return "Essa carteira não existe.";
        int quantidadeAtivos = carteira.getAtivos() == null ? 0 : carteira.getAtivos().size();
        return String.format("Carteira %s (id: %d), com %d ativo(s).",
                carteira.getNome(), carteira.getId(), quantidadeAtivos);
    }

    @Tool(name = "preparaCriacaoCarteira", description = """
            Prepara a criação de uma carteira de investimentos e solicita confirmação.

            Utilize quando o usuário solicitar a criação
            de uma nova carteira e informar seu nome.

            Caso o nome não seja informado, solicite
            essa informação antes de executar.
            """
    )
    public String createCarteira(
            @ToolParam(description = "Nome da nova carteira") String nome,
            ToolContext context){
        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);
        String conversationId = ToolContextSupport.requireConversationId(context);

        if(nome == null || nome.isBlank()){
            return "Informe o nome da carteira.";
        }

        String nomeNormalizado = nome.trim();
        return pendingOperationService.request(conversationId,
                String.format("Confirmar criação da carteira %s?", nomeNormalizado),
                () -> {
                    CarteiraDomain domain = new CarteiraDomain();
                    domain.setIdTelegramUser(telegramUserId);
                    domain.setNome(nomeNormalizado);
                    domain.setDataCriacao(LocalDateTime.now());
                    CarteiraDomain carteira = cadastraCarteiraUseCase.cadastraCarteira(domain);
                    return String.format("Carteira %s criada com sucesso (id: %d).",
                            carteira.getNome(), carteira.getId());
                });
    }


    @Tool(name = "preparaEncerramentoCarteira", description = """
            Prepara o encerramento de uma carteira de investimentos e solicita confirmação.

            Utilize quando o usuário solicitar a deleção ou encerramento
            de uma carteira e informar seu nome.

            Caso o nome não seja informado, solicite
            essa informação antes de executar.
            """
    )
    public String deleteCarteira(
            @ToolParam(description = "Nome exato da carteira a encerrar") String nome,
            ToolContext context){
        Long telegramUserId = ToolContextSupport.requireTelegramUserId(context);
        String conversationId = ToolContextSupport.requireConversationId(context);

        if(nome == null || nome.isBlank()){
            return "Informe o nome da carteira.";
        }

        CarteiraDomain domain = consultaCarteiraUseCase
                .consultaCarteiraByNomeETelegramUser(nome.trim(), telegramUserId);
        if(domain == null || domain.getId() == null) {
            return "Não encontrei nenhuma carteira com esse nome.";
        }

        return pendingOperationService.request(conversationId,
                String.format("Confirmar encerramento da carteira %s?", domain.getNome()),
                () -> {
                    encerraCarteiraUseCase.encerraCarteira(domain.getId());
                    return String.format("Carteira %s foi encerrada.", domain.getNome());
                });
    }
}
