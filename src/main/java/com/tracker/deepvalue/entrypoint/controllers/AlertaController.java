package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.AlertaApi;
import com.tracker.deepValueDomain.gen.model.AlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.AlertaResponseDto;
import com.tracker.deepValueDomain.gen.model.AtualizarStatusAlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.StatusAlertaEnumDto;
import com.tracker.deepvalue.application.usecase.alerta.*;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.AlertaPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class AlertaController implements AlertaApi {

    private final AtualizaAlertaUseCase atualizaAlertaUseCase;
    private final ConsultaAlertaUseCase consultaAlertaUseCase;
    private final ConsultaAllAlertaUseCase consultaAllAlertaUseCase;
    private final CadastraAlertaUseCase cadastraAlertaUseCase;
    private final DeletaAlertaUseCase deletaAlertaUseCase;

    public AlertaController(AtualizaAlertaUseCase atualizaAlertaUseCase,
                            ConsultaAlertaUseCase consultaAlertaUseCase,
                            ConsultaAllAlertaUseCase consultaAllAlertaUseCase,
                            CadastraAlertaUseCase cadastraAlertaUseCase,
                            DeletaAlertaUseCase deletaAlertaUseCase) {
        this.atualizaAlertaUseCase = atualizaAlertaUseCase;
        this.consultaAlertaUseCase = consultaAlertaUseCase;
        this.consultaAllAlertaUseCase = consultaAllAlertaUseCase;
        this.cadastraAlertaUseCase = cadastraAlertaUseCase;
        this.deletaAlertaUseCase = deletaAlertaUseCase;
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _atualizarStatusAlerta(Long idAlerta, AtualizarStatusAlertaRequestDto atualizarStatusAlertaRequestDto) {
        StatusAlertaEnum statusAlertaEnum = AlertaPresenters.toStatusAlertaEnum(atualizarStatusAlertaRequestDto.getStatus());
        atualizaAlertaUseCase.atualizaAlerta(idAlerta, statusAlertaEnum);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _consultarAlertaPorId(Long idAlerta) {
        AlertaDomain domain = consultaAlertaUseCase.consultaAlertaPorId(idAlerta);
        AlertaResponseDto response = AlertaPresenters.toAlertaResponseDto(domain);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _criarAlerta(Long idCarteira, AlertaRequestDto alertaRequestDto) {
        AlertaDomain domain = AlertaPresenters.toAlertaDomain(alertaRequestDto);
        cadastraAlertaUseCase.cadastraAlerta(idCarteira, domain);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<List<AlertaResponseDto>> _listarAlertasPorCarteira(Long idCarteira, StatusAlertaEnumDto status) {
        StatusAlertaEnum statusAlertaEnum = AlertaPresenters.toStatusAlertaEnum(status);
        List<AlertaResponseDto> domains = consultaAllAlertaUseCase.consultaAllAlertas(idCarteira, statusAlertaEnum)
                .stream().map(AlertaPresenters::toAlertaResponseDto).toList();
        return ResponseEntity.ok(domains);
    }

    @Override
    public ResponseEntity<Void> _removerAlerta(Long idAlerta) {
        deletaAlertaUseCase.cancelaAlerta(idAlerta);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
