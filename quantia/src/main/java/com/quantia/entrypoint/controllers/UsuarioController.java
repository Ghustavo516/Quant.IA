package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.usuario.ConsultaUsuarioUseCase;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.model.UsuarioDomain;
import com.quantia.entrypoint.controllers.mappers.UsuarioDtoMapper;
import com.quantia.generated.api.UsuarioApi;
import com.quantia.generated.model.UsuarioResponseDto;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@ConditionalOnProperty(name = "quantia.api.enabled", havingValue = "true")
public class UsuarioController implements UsuarioApi {

    private final ConsultaUsuarioUseCase useCase;
    private final UsuarioTelegramUseCase usuarios;
    private final UsuarioDtoMapper mapper;

    public UsuarioController(
            ConsultaUsuarioUseCase useCase,
            UsuarioTelegramUseCase usuarios,
            UsuarioDtoMapper mapper) {
        this.useCase = useCase;
        this.usuarios = usuarios;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<UsuarioResponseDto> consultarUsuario(Long telegramId) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        UsuarioDomain usuario = useCase.consultar(idUsuario);
        UsuarioResponseDto response = mapper.toResponse(usuario);
        return ResponseEntity.ok(response);
    }
}
