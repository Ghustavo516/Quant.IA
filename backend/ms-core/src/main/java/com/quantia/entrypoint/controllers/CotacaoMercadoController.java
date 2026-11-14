package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.model.Cotacao;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/mercado/cotacoes")
public class CotacaoMercadoController {

    private final CotacaoMercadoUseCase useCase;

    public CotacaoMercadoController(CotacaoMercadoUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/{ticket}")
    public Cotacao consultar(@PathVariable String ticket) {
        return useCase.consultarUltima(ticket);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Cotacao registrar(@RequestBody RegistrarCotacaoRequest request) {
        return useCase.registrar(request.ticket(), request.preco(), request.data(), request.fonte());
    }

    public record RegistrarCotacaoRequest(String ticket, BigDecimal preco, LocalDateTime data, String fonte) {
    }
}
