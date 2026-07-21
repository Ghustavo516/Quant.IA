package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.AlertaApi;
import com.tracker.deepValueDomain.gen.model.AlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.AlertaResponseDto;
import com.tracker.deepValueDomain.gen.model.AtualizarStatusAlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.StatusAlertaEnumDto;
import com.tracker.deepvalue.application.usecase.alerta.AtualizaAlertaUseCase;
import com.tracker.deepvalue.application.usecase.alerta.CadastraAlertaUseCase;
import com.tracker.deepvalue.application.usecase.alerta.ConsultaAlertaUseCase;
import com.tracker.deepvalue.application.usecase.alerta.DeletaAlertaUseCase;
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
    private final AtualizaAlertaUseCase atualizaAlertaUseCase;
    private final DeletaAlertaUseCase deletaAlertaUseCase;

    public AlertaController(CadastraAlertaUseCase cadastraAlertaUseCase,
                            ConsultaAlertaUseCase consultaAlertaUseCase,
                            AtualizaAlertaUseCase atualizaAlertaUseCase,
                            DeletaAlertaUseCase deletaAlertaUseCase) {
        this.cadastraAlertaUseCase = cadastraAlertaUseCase;
        this.consultaAlertaUseCase = consultaAlertaUseCase;
        this.atualizaAlertaUseCase = atualizaAlertaUseCase;
        this.deletaAlertaUseCase = deletaAlertaUseCase;
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _criarAlerta(Long idCarteira, AlertaRequestDto alertaRequestDto) {
//        AlertaDomain domain = AlertaDtoMappers.INSTANCE.toAlertaDomain(alertaRequestDto);
//        cadastraAlertaUseCase.cadastraAlerta(domain, idCarteira);
        //todo modificar essa logica para buscar a carteira e fazr a logica de negocio dentro do service não no controller
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _consultarAlertaPorId(Long idAlerta) {
        return null;
    }

    @Override
    public ResponseEntity<AlertaResponseDto> _atualizarStatusAlerta(Long idAlerta, AtualizarStatusAlertaRequestDto atualizarStatusAlertaRequestDto) {
        return null;
    }

    @Override
    public ResponseEntity<List<AlertaResponseDto>> _listarAlertasPorCarteira(Long idCarteira, StatusAlertaEnumDto status) {
        return null;
    }

    @Override
    public ResponseEntity<Void> _removerAlerta(Long idAlerta) {
        deletaAlertaUseCase.cancelaAlerta(idAlerta);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
