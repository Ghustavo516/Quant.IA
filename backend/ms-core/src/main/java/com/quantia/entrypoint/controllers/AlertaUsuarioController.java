package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.Alerta;
import com.quantia.infrastructure.config.security.SecurityUtil;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/v1/meus-alertas")
public class AlertaUsuarioController {

    private final AlertaUsuarioUseCase useCase;
    private final SecurityUtil securityUtil;

    public AlertaUsuarioController(AlertaUsuarioUseCase useCase, SecurityUtil securityUtil) {
        this.useCase = useCase;
        this.securityUtil = securityUtil;
    }

    @GetMapping
    public List<Alerta> listar() {
        return useCase.listar(usuarioAtual());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Alerta criar(@RequestBody CriarAlertaRequest request) {
        return useCase.criar(usuarioAtual(), request.ticket(), request.condicao(), request.precoAlvo());
    }

    @PostMapping("/{id}/cancelar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable Long id) {
        useCase.cancelar(usuarioAtual(), id);
    }

    private Long usuarioAtual() {
        Long id = securityUtil.getUserId();
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não identificado");
        }
        return id;
    }

    public record CriarAlertaRequest(String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo) {
    }
}
