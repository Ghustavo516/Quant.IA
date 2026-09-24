package com.quantia.entrypoint.controllers;

import com.tracker.deepValueDomain.EvolucaoRendaFixaApi;
import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaRequestDto;
import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaResponseDto;
import com.quantia.application.usecase.evolucaoRendaFixa.AtualizaEvolucaoRendaFixaUseCase;
import com.quantia.application.usecase.evolucaoRendaFixa.CadastraEvolucaoRendaFixaUseCase;
import com.quantia.application.usecase.evolucaoRendaFixa.ConsultaEvolucacaoRendaFixaUseCase;
import com.quantia.application.usecase.evolucaoRendaFixa.ConsultaTodasEvolucoesRendaFixaUseCase;
import com.quantia.application.usecase.evolucaoRendaFixa.DeletaEvolucaoRendaFixaUseCase;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;
import com.quantia.entrypoint.controllers.presenters.EvolucaoRendaFixaPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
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

        EvolucaoRendaFixaDomain domainRequest = EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaDomain(evolucaoRendaFixaRequestDto);
        EvolucaoRendaFixaDomain domain = atualizaEvolucaoRendaFixaUseCase.atualizaEvolucaoRendaFixa(idEvolucaoRendaFixa, domainRequest);
        EvolucaoRendaFixaResponseDto responseDto = EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<EvolucaoRendaFixaResponseDto> _cadastrarEvolucaoRendaFixaAtivo(Long idAtivo,
                                                                                         EvolucaoRendaFixaRequestDto evolucaoRendaFixaRequestDto) {

        EvolucaoRendaFixaDomain domainRequest = EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaDomain(evolucaoRendaFixaRequestDto);
        EvolucaoRendaFixaDomain domain = cadastraEvolucaoRendaFixaUseCase.cadastraEvolucaoRendaFixa(idAtivo, domainRequest);
        EvolucaoRendaFixaResponseDto responseDto = EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaResponseDto(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Override
    public ResponseEntity<EvolucaoRendaFixaResponseDto> _consultarEvolucaoRendaFixaPorId(Long idEvolucaoRendaFixa) {
        EvolucaoRendaFixaDomain domain = consultaEvolucacaoRendaFixaUseCase.consultaEvolucaoRendaFixa(idEvolucaoRendaFixa);
        EvolucaoRendaFixaResponseDto responseDto = EvolucaoRendaFixaPresenters.toEvolucaoRendaFixaResponseDto(domain);
        return ResponseEntity.ok(responseDto);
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
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
