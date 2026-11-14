package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.usuario.TelegramVinculoUseCase;
import com.quantia.infrastructure.config.security.SecurityUtil;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/v1/telegram/vinculo")
public class TelegramVinculoController {

    private final TelegramVinculoUseCase useCase;
    private final SecurityUtil securityUtil;

    public TelegramVinculoController(TelegramVinculoUseCase useCase, SecurityUtil securityUtil) {
        this.useCase = useCase;
        this.securityUtil = securityUtil;
    }

    @PostMapping("/codigo")
    public ResponseEntity<CodigoResponse> gerarCodigo() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new CodigoResponse(useCase.gerarCodigo(usuarioAtual()), 300));
    }

    @DeleteMapping
    public ResponseEntity<Void> desvincular() {
        useCase.desvincular(usuarioAtual());
        return ResponseEntity.noContent().build();
    }

    private Long usuarioAtual() {
        Long id = securityUtil.getUserId();
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não identificado");
        }
        return id;
    }

    public record CodigoResponse(String codigo, int expiraEmSegundos) {
    }
}
