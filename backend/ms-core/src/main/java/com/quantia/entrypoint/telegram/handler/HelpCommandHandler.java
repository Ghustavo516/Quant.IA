package com.quantia.entrypoint.telegram.handler;

import org.springframework.stereotype.Component;

/** Handlers as funcionalidadse exibidas no bot ao utilizar carcter / */

@Component
public class HelpCommandHandler implements TelegramCommandHandler {

    @Override
    public String command() {
        return "/ajuda";
    }

    @Override
    public String execute(String arguments, Long userId, Long chatId) {
        return """
                Posso ajudar você a organizar sua carteira e acompanhar preços. Experimente:

                • Crie uma carteira chamada Principal.
                • Quais são as minhas carteiras?
                • Mostre a carteira de ID 1.
                • Cadastre PETR4, Petrobras, como ação.
                • Registre uma compra de 10 unidades de PETR4 por R$ 35,50 cada na carteira de ID 1.
                • Registre a venda de 3 unidades de PETR4 por R$ 40,00 cada na carteira de ID 1.
                • Qual é a cotação de PETR4?
                • Crie um alerta para PETR4 quando chegar a R$ 40,00 ou mais.
                • Liste meus alertas.

                Para registrar operações e criar alertas, o ativo precisa estar cadastrado.
                Os preços podem ter atraso. Use /status para verificar se o bot está ativo.
                """;
    }
}
