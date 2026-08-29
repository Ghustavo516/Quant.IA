package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.EvolucaoRendaFixaApi;
import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaRequestDto;
import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaResponseDto;
import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.AtualizaEvolucaoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.CadastraEvolucaoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.ConsultaEvolucacaoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.ConsultaTodasEvolucoesRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.DeletaEvolucaoRendaFixaUseCase;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.EvolucaoRendaFixaPresenters;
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
public class EvolucaoRendaFixaController implements EvolucaoRendaFixaApi {

    private final AtualizaEvolucaoRendaFixaUseCase atualizaEvolucaoRendaFixaUseCase;
    private final CadastraEvolucaoRendaFixaUseCase cadastraEvolucaoRendaFixaUseCase;
    private final ConsultaEvolucacaoRendaFixaUseCase consultaEvolucacaoRendaFixaUseCase;
    private final ConsultaTodasEvolucoesRendaFixaUseCase consultaTodasEvolucoesRendaFixaUseCase;
    private final DeletaEvolucaoRendaFixaUseCase deletaEvolucaoRendaFixaUseCase;

    public EvolucaoRendaFixaController(AtualizaEvolucaoRendaFixaUseCase atualizaEvolucaoRendaFixaUseCase,
                                       CadastraEvolucaoRendaFixaUseCase cadastraEvolucaoRendaFixaUseCase,
                                       ConsultaEvolucacaoRendaFixaUseCase consultaEvolucacaoRendaFixaUseCase,
                                       ConsultaTodasEvolucoesRendaFixaUseCase consultaTodasEvolucoesRendaFixaUseCase,
                                       DeletaEvolucaoRendaFixaUseCase deletaEvolucaoRendaFixaUseCase) {
        this.atualizaEvolucaoRendaFixaUseCase = atualizaEvolucaoRendaFixaUseCase;
        this.cadastraEvolucaoRendaFixaUseCase = cadastraEvolucaoRendaFixaUseCase;
        this.consultaEvolucacaoRendaFixaUseCase = consultaEvolucacaoRendaFixaUseCase;
        this.consultaTodasEvolucoesRendaFixaUseCase = consultaTodasEvolucoesRendaFixaUseCase;
        this.deletaEvolucaoRendaFixaUseCase = deletaEvolucaoRendaFixaUseCase;
    }

    @Override
    public ResponseEntity<EvolucaoRendaFixaResponseDto> _atualizarEvolucaoRendaFixa(Long idEvolucaoRendaFixa,
                                                                                    EvolucaoRendaFixaRequestDto evolucaoRendaFixaRequestDto) {
        EvolucaoRendaFixaDomain domain = EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaDomain(evolucaoRendaFixaRequestDto);
        domain.setId(idEvolucaoRendaFixa);

        EvolucaoRendaFixaDomain domainUpdated = atualizaEvolucaoRendaFixaUseCase.atualizaEvolucaoRendaFixa(domain);
        return ResponseEntity.ok(EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaResponseDto(domainUpdated));
    }

    @Override
    public ResponseEntity<EvolucaoRendaFixaResponseDto> _cadastrarEvolucaoRendaFixaAtivo(Long idAtivo,
                                                                                         EvolucaoRendaFixaRequestDto evolucaoRendaFixaRequestDto) {
        EvolucaoRendaFixaDomain domain = EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaDomain(evolucaoRendaFixaRequestDto);
        AtivoRendaFixaDomain ativo = new AtivoRendaFixaDomain();
        ativo.setId(idAtivo);
        domain.setAtivoRendaFixaDomain(ativo);

        EvolucaoRendaFixaDomain domainCreated = cadastraEvolucaoRendaFixaUseCase.cadastraEvolucaoRendaFixa(domain);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaResponseDto(domainCreated));
    }

    @Override
    public ResponseEntity<EvolucaoRendaFixaResponseDto> _consultarEvolucaoRendaFixaPorId(Long idEvolucaoRendaFixa) {
        EvolucaoRendaFixaDomain domain = consultaEvolucacaoRendaFixaUseCase.consultaEvolucaoRendaFixa(idEvolucaoRendaFixa);
        return ResponseEntity.ok(EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaResponseDto(domain));
    }

    @Override
    public ResponseEntity<List<EvolucaoRendaFixaResponseDto>> _listarEvolucoesRendaFixaAtivo(Long idAtivo) {
        List<EvolucaoRendaFixaResponseDto> responseDtos = consultaTodasEvolucoesRendaFixaUseCase.consultaTodasEvolucoesRendaFixa()
                .stream()
                .filter(domain -> domain.getAtivoRendaFixaDomain() != null)
                .filter(domain -> Objects.equals(domain.getAtivoRendaFixaDomain().getId(), idAtivo))
                .map(EvolucaoRendaFixaPresenters::toEvolucaoRendaFixaResponseDto)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    @Override
    public ResponseEntity<Void> _removerEvolucaoRendaFixa(Long idEvolucaoRendaFixa) {
        deletaEvolucaoRendaFixaUseCase.deletaEvolucaoRendaFixa(idEvolucaoRendaFixa);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
