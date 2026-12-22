package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.entrypoint.controllers.mappers.MercadoDtoMapper;
import com.quantia.generated.api.CotacaoApi;
import com.quantia.generated.model.CotacaoDto;
import com.quantia.generated.model.RegistrarCotacaoRequestDto;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@ConditionalOnProperty(name = "quantia.api.enabled", havingValue = "true")
public class CotacaoMercadoController implements CotacaoApi {

    private final CotacaoMercadoUseCase useCase;
    private final MercadoDtoMapper mapper;

    public CotacaoMercadoController(CotacaoMercadoUseCase useCase, MercadoDtoMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<CotacaoDto> consultarCotacao(String ticket) {
        CotacaoDomain cotacao = useCase.consultarUltima(ticket);
        return ResponseEntity.ok(mapper.toResponse(cotacao));
    }

    @Override
    public ResponseEntity<CotacaoDto> registrarCotacao(RegistrarCotacaoRequestDto request) {
        LocalDateTime data = mapper.toData(request.getData());
        CotacaoDomain cotacao =
                useCase.registrar(
                        request.getTicket(), request.getPreco(), data, request.getFonte());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(cotacao));
    }
}
