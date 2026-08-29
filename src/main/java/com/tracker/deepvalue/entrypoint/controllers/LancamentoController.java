package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.LancamentoApi;
import com.tracker.deepValueDomain.gen.model.LancamentoRequestDto;
import com.tracker.deepValueDomain.gen.model.LancamentoResponseDto;
import com.tracker.deepvalue.application.usecase.lancamento.*;
import com.tracker.deepvalue.domain.model.LancamentoDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.LancamentoPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class LancamentoController implements LancamentoApi {

    private final CadastraLancamentoUseCase cadastraLancamentoUseCase;
    private final AtualizaLancamentoUseCase atualizaLancamentoUseCase;
    private final ConsultaLancamentoUseCase consultaLancamentoUseCase;
    private final ConsultaTodosLancamentoUseCase consultaTodosLancamentoUseCase;
    private final DeletaLancamentoUseCase deletaLancamentoUseCase;

    public LancamentoController(CadastraLancamentoUseCase cadastraLancamentoUseCase,
                                AtualizaLancamentoUseCase atualizaLancamentoUseCase,
                                ConsultaLancamentoUseCase consultaLancamentoUseCase,
                                ConsultaTodosLancamentoUseCase consultaTodosLancamentoUseCase,
                                DeletaLancamentoUseCase deletaLancamentoUseCase) {
        this.cadastraLancamentoUseCase = cadastraLancamentoUseCase;
        this.atualizaLancamentoUseCase = atualizaLancamentoUseCase;
        this.consultaLancamentoUseCase = consultaLancamentoUseCase;
        this.consultaTodosLancamentoUseCase = consultaTodosLancamentoUseCase;
        this.deletaLancamentoUseCase = deletaLancamentoUseCase;
    }

    @Override
    public ResponseEntity<LancamentoResponseDto> _atualizarLancamento(Long idLancamento, LancamentoRequestDto lancamentoRequestDto) {
        LancamentoDomain domain = LancamentoPresenters.toLancamentoDomain(lancamentoRequestDto);
        LancamentoDomain domainUpdated = atualizaLancamentoUseCase.atualiza(idLancamento, domain);
        return ResponseEntity.ok(LancamentoPresenters.toLancamentoResponseDto(domainUpdated));
    }

    @Override
    public ResponseEntity<LancamentoResponseDto> _cadastrarLancamentoCarteira(Long idCarteira, LancamentoRequestDto lancamentoRequestDto) {
        LancamentoDomain domain = LancamentoPresenters.toLancamentoDomain(lancamentoRequestDto);
        LancamentoDomain domainCreated = cadastraLancamentoUseCase.cadastra(idCarteira, domain);
        return ResponseEntity.ok(LancamentoPresenters.toLancamentoResponseDto(domainCreated));
    }

    @Override
    public ResponseEntity<LancamentoResponseDto> _consultarLancamentoPorId(Long idLancamento) {
        LancamentoDomain domain = consultaLancamentoUseCase.consultaLancamento(idLancamento);
        LancamentoResponseDto responseDto = LancamentoPresenters.toLancamentoResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<List<LancamentoResponseDto>> _listarLancamentosCarteira(Long idCarteira) {
        List<LancamentoResponseDto> responseDtos = consultaTodosLancamentoUseCase.consultaTodosLancamentos(idCarteira)
                .stream().map(LancamentoPresenters::toLancamentoResponseDto).toList();
        return ResponseEntity.ok(responseDtos);
    }

    @Override
    public ResponseEntity<Void> _removerLancamento(Long idLancamento) {
        deletaLancamentoUseCase.deletaLancamento(idLancamento);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
