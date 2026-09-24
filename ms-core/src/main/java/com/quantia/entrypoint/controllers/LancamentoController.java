package com.quantia.entrypoint.controllers;

import com.tracker.deepValueDomain.LancamentoApi;
import com.tracker.deepValueDomain.gen.model.LancamentoRequestDto;
import com.tracker.deepValueDomain.gen.model.LancamentoResponseDto;
import com.quantia.application.usecase.lancamento.*;
import com.quantia.domain.model.LancamentoDomain;
import com.quantia.entrypoint.controllers.presenters.LancamentoPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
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
    public ResponseEntity<LancamentoResponseDto> atualizarLancamento(Long idLancamento, LancamentoRequestDto lancamentoRequestDto) {
        LancamentoDomain domainRequest = LancamentoPresenters.toLancamentoDomain(lancamentoRequestDto);
        LancamentoDomain domain = atualizaLancamentoUseCase.atualiza(idLancamento, domainRequest);
        LancamentoResponseDto responseDto = LancamentoPresenters.toLancamentoResponseDto(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Override
    public ResponseEntity<LancamentoResponseDto> cadastrarLancamentoCarteira(Long idCarteira, LancamentoRequestDto lancamentoRequestDto) {
        LancamentoDomain domainRequest = LancamentoPresenters.toLancamentoDomain(lancamentoRequestDto);
        LancamentoDomain domain = cadastraLancamentoUseCase.cadastra(idCarteira, domainRequest);
        LancamentoResponseDto responseDto = LancamentoPresenters.toLancamentoResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<LancamentoResponseDto> consultarLancamentoPorId(Long idLancamento) {
        LancamentoDomain domain = consultaLancamentoUseCase.consultaLancamento(idLancamento);
        LancamentoResponseDto responseDto = LancamentoPresenters.toLancamentoResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<List<LancamentoResponseDto>> listarLancamentosCarteira(Long idCarteira) {
        List<LancamentoResponseDto> responseDtos = consultaTodosLancamentoUseCase.consultaTodosLancamentos(idCarteira)
                .stream().map(LancamentoPresenters::toLancamentoResponseDto).toList();
        return ResponseEntity.ok(responseDtos);
    }

    @Override
    public ResponseEntity<Void> removerLancamento(Long idLancamento) {
        deletaLancamentoUseCase.deletaLancamento(idLancamento);
        return ResponseEntity.noContent().build();
    }
}
