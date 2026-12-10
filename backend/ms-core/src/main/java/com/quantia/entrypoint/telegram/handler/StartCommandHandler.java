package com.quantia.entrypoint.telegram.handler;

import com.quantia.application.usecase.usuario.UsuarioUseCase;
import org.springframework.stereotype.Component;

/** Handlers as funcionalidadse exibidas no bot ao utilizar carcter / */

@Component
public class StartCommandHandler implements TelegramCommandHandler {

    private final UsuarioUseCase usuarios;

    public StartCommandHandler(UsuarioUseCase usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public String command() { return "/start"; }

    @Override
    public String execute(String arguments, Long userId, Long chatId) {
        usuarios.obterOuCriar(userId, chatId);
        return "Olá! Sou a inteligência financeira do Quant.IA. "
                + "Pode conversar comigo sobre investimentos, criar sua carteira e registrar seus ativos. "
                + "Envie /ajuda para ver exemplos do que posso fazer.";
    }
}
