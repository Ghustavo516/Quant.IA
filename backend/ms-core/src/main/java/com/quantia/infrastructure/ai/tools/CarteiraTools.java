package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.quantia.domain.model.CarteiraDomain;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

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

    public CarteiraTools(ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase) {
        this.consultaAllCarteirasUseCase = consultaAllCarteirasUseCase;
    }

    @Tool(name = "listarCarteiras", description = """
            Consulta as carteiras de investimentos do usuário.
            Utilize quando o usuário perguntar quais carteiras possui ou solicitar uma listagem de suas carteiras.
            """)
    public String getAllCarteiras(ToolContext context){
        Long userId = (Long) context.getContext().get("userId");

        List<CarteiraDomain> carteiras = consultaAllCarteirasUseCase.consultaAllCarteriras(userId);

        if(!carteiras.isEmpty()){
            return carteiras.stream().map(CarteiraDomain::getNome).collect(Collectors.joining("\n"));
        }
        return "Você não possui nenhuma carteira cadastrasda";
    }

    //todo: tenho que implementar um desse para cada operação do meu serviço
}
