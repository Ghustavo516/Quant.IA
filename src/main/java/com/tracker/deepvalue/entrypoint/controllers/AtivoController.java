package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.AtivoApi;
import com.tracker.deepValueDomain.gen.model.AtivoRequestDto;
import com.tracker.deepValueDomain.gen.model.AtivoResponseDto;
import com.tracker.deepvalue.application.usecase.ativo.*;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.AtivoPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class AtivoController implements AtivoApi {

    private final CadastraAtivoUseCase cadastraAtivoUseCase;
    private final ConsultaAtivoUseCase consultaAtivoUseCase;
    private final ConsultaAllAtivoUseCase consultaAllAtivoUseCase;
    private final AtualizaAtivoUseCase atualizaAtivoUseCase;
    private final DeletaAtivoUseCase deletaAtivoUseCase;

    public AtivoController(CadastraAtivoUseCase cadastraAtivoUseCase,
                           ConsultaAtivoUseCase consultaAtivoUseCase,
                           ConsultaAllAtivoUseCase consultaAllAtivoUseCase,
                           AtualizaAtivoUseCase atualizaAtivoUseCase,
                           DeletaAtivoUseCase deletaAtivoUseCase) {
        this.cadastraAtivoUseCase = cadastraAtivoUseCase;
        this.consultaAtivoUseCase = consultaAtivoUseCase;
        this.consultaAllAtivoUseCase = consultaAllAtivoUseCase;
        this.atualizaAtivoUseCase = atualizaAtivoUseCase;
        this.deletaAtivoUseCase = deletaAtivoUseCase;
    }

    @Override
    public ResponseEntity<AtivoResponseDto> _atualizarAtivo(Long idAtivo, AtivoRequestDto ativoRequestDto) {
        AtivoDomain domain = AtivoPresenters.toAtivoDomain(ativoRequestDto);
        domain.setId(idAtivo);
        AtivoDomain domainUpdated = atualizaAtivoUseCase.atualiza(domain);
        return ResponseEntity.ok(AtivoPresenters.toAtivoResponseDto(domainUpdated));
    }

    @Override
    public ResponseEntity<AtivoResponseDto> _cadastrarAtivo(AtivoRequestDto ativoRequestDto) {
        AtivoDomain domain = AtivoPresenters.toAtivoDomain(ativoRequestDto);
        AtivoDomain domainSave = cadastraAtivoUseCase.cadastraAtivo(domain);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AtivoPresenters.toAtivoResponseDto(domainSave));
    }

    @Override
    public ResponseEntity<AtivoResponseDto> _consultarAtivoPorId(Long idAtivo) {
        AtivoDomain domain = consultaAtivoUseCase.consultaAtivo(idAtivo);
        AtivoResponseDto responseDto = AtivoPresenters.toAtivoResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<List<AtivoResponseDto>> _listarAtivos() {
        List<AtivoResponseDto> domains = consultaAllAtivoUseCase.consultaAllAtivos()
                .stream().map(AtivoPresenters::toAtivoResponseDto).toList();
        return ResponseEntity.ok(domains);
    }

    @Override
    public ResponseEntity<Void> _removerAtivo(Long idAtivo) {
        deletaAtivoUseCase.deletaTicket(idAtivo);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
