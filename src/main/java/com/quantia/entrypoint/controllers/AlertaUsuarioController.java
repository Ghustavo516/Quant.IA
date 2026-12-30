package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.entrypoint.controllers.mappers.MercadoDtoMapper;
import com.quantia.generated.api.AlertaApi;
import com.quantia.generated.model.AlertaDto;
import com.quantia.generated.model.CriarAlertaRequestDto;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@ConditionalOnProperty(name = "quantia.api.enabled", havingValue = "true")
public class AlertaUsuarioController implements AlertaApi {

    private final AlertaUsuarioUseCase useCase;
    private final UsuarioTelegramUseCase usuarios;
    private final MercadoDtoMapper mapper;

    public AlertaUsuarioController(AlertaUsuarioUseCase useCase,
                                   UsuarioTelegramUseCase usuarios,
                                   MercadoDtoMapper mapper) {
        this.useCase = useCase;
        this.usuarios = usuarios;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<List<AlertaDto>> listarAlertas(Long telegramId) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        List<AlertaDomain> alertaList = useCase.listar(idUsuario);
        List<AlertaDto> response = mapper.toAlertas(alertaList);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<AlertaDto> criarAlerta(Long telegramId, CriarAlertaRequestDto request) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        TipoCondicaoAlertaEnum condicao = mapper.toCondicao(request.getCondicao());
        AlertaDomain alerta = useCase.criar(idUsuario, request.getTicket(), condicao, request.getPrecoAlvo());
        AlertaDto response = mapper.toResponse(alerta);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<Void> cancelarAlerta(Long id, Long telegramId) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        useCase.cancelar(idUsuario, id);
        return ResponseEntity.noContent().build();
    }
}
