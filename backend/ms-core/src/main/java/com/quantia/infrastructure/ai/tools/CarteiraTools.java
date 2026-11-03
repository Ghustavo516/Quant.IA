package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.carteira.CadastraCarteiraUseCase;
import com.quantia.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.quantia.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.quantia.application.usecase.carteira.EncerraCarteiraUseCase;
import com.quantia.domain.model.CarteiraDomain;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.DataFormatException;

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

    public CarteiraTools(ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase,
                         CadastraCarteiraUseCase cadastraCarteiraUseCase,
                         ConsultaCarteiraUseCase consultaCarteiraUseCase,
                         EncerraCarteiraUseCase encerraCarteiraUseCase) {
        this.consultaAllCarteirasUseCase = consultaAllCarteirasUseCase;
        this.cadastraCarteiraUseCase = cadastraCarteiraUseCase;
        this.consultaCarteiraUseCase = consultaCarteiraUseCase;
        this.encerraCarteiraUseCase = encerraCarteiraUseCase;
    }

    @Tool(name = "listarCarteiras", description = """
            Consulta todas as carteiras de investimentos do usuário.
            Utilize quando o usuário perguntar quais carteiras possui ou solicitar uma listagem de todas as suas carteiras.
            """)
    public String getAllCarteiras(ToolContext context){
        Long userId = (Long) context.getContext().get("userId");

        List<CarteiraDomain> carteiras = consultaAllCarteirasUseCase.consultaAllCarteiraByUser(userId);

        if(!carteiras.isEmpty()){
            return carteiras.stream().map(CarteiraDomain::getNome).collect(Collectors.joining("\n"));
        }
        return "Você não possui nenhuma carteira cadastrada.";
    }


    @Tool(name = "obtemCarteira", description = """
            Consulta a carteira de investimento do usuario.
            Utilize quando o usuario perguntar ou solicitar sobre uma carteira especifica que ele tem cadastrada. 
            
            Caso o nome não seja informado, solicite essa informação antes de executar. 
            """)
    public String getCarteira(String nome, ToolContext context){
        Long userId = (Long) context.getContext().get("userId");

        CarteiraDomain carteira = consultaCarteiraUseCase.consultaCarteiraByNome(nome, userId);

        if(carteira == null) return "Essa carteira não existe.";
        return carteira.getNome();
    }

    @Tool(name = "criarCarteira", description = """
            Cria uma carteira de investimentos.

            Utilize quando o usuário solicitar a criação
            de uma nova carteira e informar seu nome.

            Caso o nome não seja informado, solicite
            essa informação antes de executar.
            """
    )
    public String createCarteira(String nome, ToolContext context){
        Long userId = (Long) context.getContext().get("userId");

        if(nome == null || nome.isBlank()){
            return "Informe o nome da carteira";
        }

        CarteiraDomain domain = new CarteiraDomain();
        domain.setIdUsuario(userId);
        domain.setNome(nome);
        domain.setDataCriacao(LocalDateTime.now());

        CarteiraDomain carteiraDomain = cadastraCarteiraUseCase.cadastraCarteira(domain);

        return "Carteira criada com sucesso!, " + carteiraDomain.getNome();
    }


    @Tool(name = "deletaCarteira", description = """
            Deleta uma carteira de investimentos.

            Utilize quando o usuário solicitar a deleção ou encerramento
            de uma carteira e informar seu nome.

            Caso o nome não seja informado, solicite
            essa informação antes de executar.
            """
    )
    public String deleteCarteira(String nome, ToolContext context){
        Long userId = (Long) context.getContext().get("userId");

        if(nome == null || nome.isBlank()){
            return "Informe o nome da carteira";
        }

        CarteiraDomain domain = consultaCarteiraUseCase.consultaCarteiraByNome(nome, userId);
        if(domain == null && domain.getId() == null) return "Não encontrei nenhuma carteira com esse nome";

        encerraCarteiraUseCase.encerraCarteira(domain.getId());
        return String.format("Carteira %s foi encerrada!", domain.getNome());
    }
}
