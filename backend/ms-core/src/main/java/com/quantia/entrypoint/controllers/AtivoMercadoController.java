package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.model.AtivoVariavel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/mercado/ativos")
public class AtivoMercadoController {

    private final AtivoMercadoUseCase useCase;

    public AtivoMercadoController(AtivoMercadoUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    public List<AtivoVariavel> listar() {
        return useCase.listar();
    }

    @GetMapping("/{ticket}")
    public AtivoVariavel buscar(@PathVariable String ticket) {
        return useCase.buscar(ticket);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AtivoVariavel cadastrar(@RequestBody AtivoVariavel ativo) {
        return useCase.cadastrar(ativo);
    }
}
