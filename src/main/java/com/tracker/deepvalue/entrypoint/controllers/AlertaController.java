package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.AlertaApi;
import com.tracker.deepValueDomain.gen.model.AlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.AlertaResponseDto;
import com.tracker.deepValueDomain.gen.model.AtualizarStatusAlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.StatusAlertaEnumDto;
import com.tracker.deepvalue.application.usecase.alerta.*;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.AlertaDtoMappers;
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

    private final CadastraAlertaUseCase cadastraAlertaUseCase;
    private final ConsultaAlertaUseCase consultaAlertaUseCase;
    private final ConsultaAllAlertaUseCase consultaAllAlertaUseCase;
    private final AtualizaAlertaUseCase atualizaAlertaUseCase;
    private final DeletaAlertaUseCase deletaAlertaUseCase;

    public AlertaController(CadastraAlertaUseCase cadastraAlertaUseCase,
                            ConsultaAlertaUseCase consultaAlertaUseCase,
                            ConsultaAllAlertaUseCase consultaAllAlertaUseCase,
                            AtualizaAlertaUseCase atualizaAlertaUseCase,
                            DeletaAlertaUseCase deletaAlertaUseCase) {
        this.cadastraAlertaUseCase = cadastraAlertaUseCase;
        this.consultaAlertaUseCase = consultaAlertaUseCase;
        this.consultaAllAlertaUseCase = consultaAllAlertaUseCase;
        this.atualizaAlertaUseCase = atualizaAlertaUseCase;
        this.deletaAlertaUseCase = deletaAlertaUseCase;
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _criarAlerta(Long idCarteira, AlertaRequestDto alertaRequestDto) {
        AlertaDomain domain = AlertaDtoMappers.INSTANCE.toAlertaDomain(alertaRequestDto);
        //todo: corrige
//        cadastraAlertaUseCase.cadastraAlerta(domain, idCarteira);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _consultarAlertaPorId(Long idAlerta) {
        AlertaDomain domain = consultaAlertaUseCase.consultaAlertaPorId(idAlerta);
        AlertaResponseDto responseDto = AlertaPresenters.toAlertaResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _atualizarStatusAlerta(Long idAlerta, AtualizarStatusAlertaRequestDto atualizarStatusAlertaRequestDto) {
        StatusAlertaEnum statusAlertaEnum = AlertaPresenters.toStatusAlertaEnum(atualizarStatusAlertaRequestDto.getStatus());
        atualizaAlertaUseCase.atualizaAlerta(idAlerta, statusAlertaEnum);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Override
    public ResponseEntity<List<AlertaResponseDto>> _listarAlertasPorCarteira(Long idCarteira, StatusAlertaEnumDto status) {
        StatusAlertaEnum statusAlertaEnum = AlertaPresenters.toStatusAlertaEnum(status);
        List<AlertaDomain> alertaDomainList = consultaAllAlertaUseCase.consultaAllAlertas(idCarteira, statusAlertaEnum);
        List<AlertaResponseDto> responseDtoList = AlertaPresenters.toListAlertaResponseDto(alertaDomainList);
        return ResponseEntity.ok(responseDtoList);
    }

    @Override
    public ResponseEntity<Void> _removerAlerta(Long idAlerta) {
        deletaAlertaUseCase.cancelaAlerta(idAlerta);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
