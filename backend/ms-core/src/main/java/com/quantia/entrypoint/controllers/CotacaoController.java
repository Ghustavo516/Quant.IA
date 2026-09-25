package com.quantia.entrypoint.controllers;

import com.tracker.deepValueDomain.CotacaoApi;
import com.tracker.deepValueDomain.gen.model.CotacaoRequestDto;
import com.tracker.deepValueDomain.gen.model.CotacaoResponseDto;
import com.quantia.application.usecase.cotacao.CadastraCotacaoUseCase;
import com.quantia.application.usecase.cotacao.ConsultaCotacaoUseCase;
import com.quantia.application.usecase.cotacao.ConsultaTodosCotacoesUseCase;
import com.quantia.application.usecase.cotacao.DeletaCotacaoUseCase;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.entrypoint.controllers.presenters.CotacaoPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class CotacaoController implements CotacaoApi {

    private final CadastraCotacaoUseCase cadastraCotacaoUseCase;
    private final ConsultaCotacaoUseCase consultaCotacaoUseCase;
    private final ConsultaTodosCotacoesUseCase consultaTodosCotacoesUseCase;
    private final DeletaCotacaoUseCase deletaCotacaoUseCase;

    public CotacaoController(CadastraCotacaoUseCase cadastraCotacaoUseCase,
                             ConsultaCotacaoUseCase consultaCotacaoUseCase,
                             ConsultaTodosCotacoesUseCase consultaTodosCotacoesUseCase,
                             DeletaCotacaoUseCase deletaCotacaoUseCase) {
        this.cadastraCotacaoUseCase = cadastraCotacaoUseCase;
        this.consultaCotacaoUseCase = consultaCotacaoUseCase;
        this.consultaTodosCotacoesUseCase = consultaTodosCotacoesUseCase;
        this.deletaCotacaoUseCase = deletaCotacaoUseCase;
    }

    @Override
    public ResponseEntity<CotacaoResponseDto> cadastrarCotacaoAtivo(Long idAtivo, CotacaoRequestDto cotacaoRequestDto) {
        CotacaoDomain requestDomain = CotacaoPresenters.toCotacaoDomain(cotacaoRequestDto);
        CotacaoDomain domainCreated = cadastraCotacaoUseCase.cadastraCotacao(idAtivo, requestDomain);
        CotacaoResponseDto responseDto = CotacaoPresenters.toCotacaoResponseDto(domainCreated);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Override
    public ResponseEntity<CotacaoResponseDto> consultarCotacaoPorId(Long idCotacao) {
        CotacaoDomain domain = consultaCotacaoUseCase.consultaCotacao(idCotacao);
        CotacaoResponseDto responseDto = CotacaoPresenters.toCotacaoResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<List<CotacaoResponseDto>> listarCotacoesAtivo(Long idAtivo) {
        List<CotacaoResponseDto> responseDtos = consultaTodosCotacoesUseCase.consultaTodasCotacoes(idAtivo)
                .stream()
                .map(CotacaoPresenters::toCotacaoResponseDto)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    @Override
    public ResponseEntity<Void> removerCotacao(Long idCotacao) {
        deletaCotacaoUseCase.deletaCotacao(idCotacao);
        return ResponseEntity.noContent().build();
    }
}
