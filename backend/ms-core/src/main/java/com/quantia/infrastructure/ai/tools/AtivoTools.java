package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.ativo.CadastraAtivoUseCase;
import com.quantia.application.usecase.ativo.ConsultaAtivoUseCase;
import com.quantia.application.usecase.ativo.DeletaAtivoUseCase;
import com.quantia.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class AtivoTools {

    private final CadastraAtivoUseCase cadastraAtivoUseCase;
    private final DeletaAtivoUseCase deletaAtivoUseCase;
    private final ConsultaCarteiraUseCase consultaCarteiraUseCase;

    public AtivoTools(CadastraAtivoUseCase cadastraAtivoUseCase,
                      DeletaAtivoUseCase deletaAtivoUseCase,
                      ConsultaCarteiraUseCase consultaCarteiraUseCase) {
        this.cadastraAtivoUseCase = cadastraAtivoUseCase;
        this.deletaAtivoUseCase = deletaAtivoUseCase;
        this.consultaCarteiraUseCase = consultaCarteiraUseCase;
    }

    @Tool(name = "adicionaAtivo", description = """
            Adiciona ativo a uma carteira de investimentos do usuário.
            Utilize quando o usuário solicitar para adicionar um ativo novo dentro de um carteira.
            
            Caso o nome do ativo não seja informando, solicite essa informação antes de executar.
            Caso o nome da carteira não esteja no contexto da conversa, solicite essa informação antes de executar.
            """)
    public String cadastraAtivoCarteira(String ativo, String nomeCarteira, ToolContext context){

        Long userId = (Long) context.getContext().get("userId");

        if(nomeCarteira == null || nomeCarteira.isBlank()){
            return "Você precisa informar qual carteira devo realizar essa operação.";
        }

        CarteiraDomain carteiraDomain = consultaCarteiraUseCase.consultaCarteiraByNome(nomeCarteira, userId);

        if(carteiraDomain == null){
            return "Não encontrei essa carteira.";
        }

        //todo: terminar esse metodo

        //Vou ter que realizar uma consulta em um api para validar e preencher algumas campos
        AtivoVariavelDomain ativoDomain = new AtivoVariavelDomain();
        ativoDomain.setNome(ativo);
        ativoDomain.setPrecoAtual(null);
        ativoDomain.setSetor(null);
        ativoDomain.setTipoVariavelEnum(null);

        ativoDomain.setCarteiraDomain(carteiraDomain);

        return String.format("%s adicionado a carteira %s com sucesso", ativo, carteiraDomain.getNome());
    }


    @Tool(name = "removeAtivo", description = """
            Remove ativo a uma carteira de investimentos do usuário.
            Utilize quando o usuário solicitar para remover um ativo novo dentro de um carteira.
            
            Caso o nome do ativo não seja informando, solicite essa informação antes de executar.
            Caso o nome da carteira não esteja no contexto da conversa, solicite essa informação antes de executar.
            """)
    public String removeAtivoCarteira(String ativo, String nomeCarteira, ToolContext context){
        Long userId = (Long) context.getContext().get("userId");

        if(ativo == null || ativo.isBlank()){
            return "Você precisa informar qual ativo deseja remvoer.";
        }

        if(nomeCarteira == null || nomeCarteira.isBlank()){
            return "Você precisa informar qual carteira devo realizar essa operação.";
        }

        CarteiraDomain carteiraDomain = consultaCarteiraUseCase.consultaCarteiraByNome(nomeCarteira, userId);

        if(carteiraDomain != null){
            AtivoDomain ativos = carteiraDomain.getAtivos().stream()
                    .filter(a -> a.getNome().equals(ativo))
                    .findFirst().orElse(null);

            deletaAtivoUseCase.deletaTicket(ativos.getId());
            return "Ativo removido da carteira de investimento";
        }
        return "Não consegui remover o ativo da carteira";
    }
}
