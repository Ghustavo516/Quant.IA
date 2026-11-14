package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.usuario.ConsultaUsuarioUseCase;
import com.quantia.domain.model.Alerta;
import com.quantia.infrastructure.config.security.SecurityUtil;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/v1/meu-usuario")
public class UsuarioController {

    private final ConsultaUsuarioUseCase useCase;
    private final SecurityUtil securityUtil;

    public UsuarioController(ConsultaUsuarioUseCase useCase, SecurityUtil securityUtil) {
        this.useCase = useCase;
        this.securityUtil = securityUtil;
    }

    @GetMapping
    public UsuarioResponse consultar() {
        Long id = securityUtil.getUserId();
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não identificado");
        }
        var usuario = useCase.consultar(id);
        return new UsuarioResponse(usuario.getIdUsuario(), usuario.getIdTelegramUsuario(),
                usuario.getCarteiras().stream().map(CarteiraUsuarioController.CarteiraResponse::de).toList(),
                usuario.getAlertas());
    }

    public record UsuarioResponse(Long idUsuario, Long idTelegramUsuario,
                                  List<CarteiraUsuarioController.CarteiraResponse> carteiras,
                                  List<Alerta> alertas) {
    }
}
