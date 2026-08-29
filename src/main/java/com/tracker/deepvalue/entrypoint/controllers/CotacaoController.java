package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.CotacaoApi;
import com.tracker.deepValueDomain.gen.model.CotacaoRequestDto;
import com.tracker.deepValueDomain.gen.model.CotacaoResponseDto;
import com.tracker.deepvalue.application.usecase.cotacao.CadastraCotacaoUseCase;
import com.tracker.deepvalue.application.usecase.cotacao.ConsultaCotacaoUseCase;
import com.tracker.deepvalue.application.usecase.cotacao.ConsultaTodosCotacoesUseCase;
import com.tracker.deepvalue.application.usecase.cotacao.DeletaCotacaoUseCase;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.domain.model.CotacaoDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.CotacaoPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("/v1")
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
    public ResponseEntity<CotacaoResponseDto> _cadastrarCotacaoAtivo(Long idAtivo, CotacaoRequestDto cotacaoRequestDto) {
        CotacaoDomain domain = CotacaoPresenters.toCotacaoDomain(cotacaoRequestDto);
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setId(idAtivo);
        domain.setAtivoVariavelDomain(ativo);

        CotacaoDomain domainCreated = cadastraCotacaoUseCase.cadastraCotacao(domain);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CotacaoPresenters.toCotacaoResponseDto(domainCreated));
    }

    @Override
    public ResponseEntity<CotacaoResponseDto> _consultarCotacaoPorId(Long idCotacao) {
        CotacaoDomain domain = consultaCotacaoUseCase.consultaCotacao(idCotacao);
        return ResponseEntity.ok(CotacaoPresenters.toCotacaoResponseDto(domain));
    }

    @Override
    public ResponseEntity<List<CotacaoResponseDto>> _listarCotacoesAtivo(Long idAtivo) {
        List<CotacaoResponseDto> responseDtos = consultaTodosCotacoesUseCase.consultaTodasCotacoes()
                .stream()
                .filter(domain -> domain.getAtivoVariavelDomain() != null)
                .filter(domain -> Objects.equals(domain.getAtivoVariavelDomain().getId(), idAtivo))
                .map(CotacaoPresenters::toCotacaoResponseDto)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    @Override
    public ResponseEntity<Void> _removerCotacao(Long idCotacao) {
        deletaCotacaoUseCase.deletaCotacao(idCotacao);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
