package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.entrypoint.controllers.mappers.MercadoDtoMapper;
import com.quantia.generated.api.AtivoApi;
import com.quantia.generated.model.AtivoDto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@ConditionalOnProperty(
    name="quantia.api.enabled",
    havingValue = "true"
)
public class AtivoMercadoController implements AtivoApi {

    private final AtivoMercadoUseCase useCase;
    private final MercadoDtoMapper mapper;

    public AtivoMercadoController(AtivoMercadoUseCase useCase, MercadoDtoMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<List<AtivoDto>> listarAtivos() {
        List<AtivoVariavelDomain> ativoList = useCase.listar();
        List<AtivoDto> response = mapper.toAtivos(ativoList);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<AtivoDto> buscarAtivo(String ticket) {
        AtivoVariavelDomain ativo = useCase.buscar(ticket);
        AtivoDto response = mapper.toResponse(ativo);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<AtivoDto> cadastrarAtivo(AtivoDto ativo) {
        AtivoVariavelDomain ativoDomain = mapper.toDomain(ativo);
        AtivoVariavelDomain ativoCadastrado = useCase.cadastrar(ativoDomain);
        AtivoDto response = mapper.toResponse(ativoCadastrado);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
