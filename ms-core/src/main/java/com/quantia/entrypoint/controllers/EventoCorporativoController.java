package com.quantia.entrypoint.controllers;

import com.tracker.deepValueDomain.EventoCorporativoApi;
import com.tracker.deepValueDomain.gen.model.EventoCorporativoRequestDto;
import com.tracker.deepValueDomain.gen.model.EventoCorporativoResponseDto;
import com.quantia.application.usecase.eventoCorporativo.AtualizaEventoCorporativoUseCase;
import com.quantia.application.usecase.eventoCorporativo.CadastroEventoCorporativoUseCase;
import com.quantia.application.usecase.eventoCorporativo.ConsultaEventoCorporativoUseCase;
import com.quantia.application.usecase.eventoCorporativo.ConsultaTodosEventosCorporativosUseCase;
import com.quantia.application.usecase.eventoCorporativo.DeletaEventoCorporativoUseCase;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.EventoCorporativoDomain;
import com.quantia.entrypoint.controllers.presenters.EventoCorporativoPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
public class EventoCorporativoController implements EventoCorporativoApi {

    private final AtualizaEventoCorporativoUseCase atualizaEventoCorporativoUseCase;
    private final CadastroEventoCorporativoUseCase cadastroEventoCorporativoUseCase;
    private final ConsultaEventoCorporativoUseCase consultaEventoCorporativoUseCase;
    private final ConsultaTodosEventosCorporativosUseCase consultaTodosEventosCorporativosUseCase;
    private final DeletaEventoCorporativoUseCase deletaEventoCorporativoUseCase;

    public EventoCorporativoController(AtualizaEventoCorporativoUseCase atualizaEventoCorporativoUseCase,
                                       CadastroEventoCorporativoUseCase cadastroEventoCorporativoUseCase,
                                       ConsultaEventoCorporativoUseCase consultaEventoCorporativoUseCase,
                                       ConsultaTodosEventosCorporativosUseCase consultaTodosEventosCorporativosUseCase,
                                       DeletaEventoCorporativoUseCase deletaEventoCorporativoUseCase) {
        this.atualizaEventoCorporativoUseCase = atualizaEventoCorporativoUseCase;
        this.cadastroEventoCorporativoUseCase = cadastroEventoCorporativoUseCase;
        this.consultaEventoCorporativoUseCase = consultaEventoCorporativoUseCase;
        this.consultaTodosEventosCorporativosUseCase = consultaTodosEventosCorporativosUseCase;
        this.deletaEventoCorporativoUseCase = deletaEventoCorporativoUseCase;
    }

    @Override
    public ResponseEntity<EventoCorporativoResponseDto> _atualizarEventoCorporativo(Long idEventoCorporativo,
                                                                                    EventoCorporativoRequestDto eventoCorporativoRequestDto) {

        EventoCorporativoDomain domainRequest = EventoCorporativoPresenters.toEventoCorporativoDomain(eventoCorporativoRequestDto);
        EventoCorporativoDomain domain = atualizaEventoCorporativoUseCase.atualizaEventoCorporativo(idEventoCorporativo, domainRequest);
        EventoCorporativoResponseDto responseDto = EventoCorporativoPresenters.toEventoCorporativoResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<EventoCorporativoResponseDto> _cadastrarEventoCorporativoAtivo(Long idAtivo,
                                                                                         EventoCorporativoRequestDto eventoCorporativoRequestDto) {

        EventoCorporativoDomain domainRequest = EventoCorporativoPresenters.toEventoCorporativoDomain(eventoCorporativoRequestDto);
        EventoCorporativoDomain domain = cadastroEventoCorporativoUseCase.cadastraEventoCorporativo(idAtivo, domainRequest);
        EventoCorporativoResponseDto responseDto = EventoCorporativoPresenters.toEventoCorporativoResponseDto(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Override
    public ResponseEntity<EventoCorporativoResponseDto> _consultarEventoCorporativoPorId(Long idEventoCorporativo) {
        EventoCorporativoDomain domain = consultaEventoCorporativoUseCase.consultaEventoCorporativo(idEventoCorporativo);
        EventoCorporativoResponseDto responseDto = EventoCorporativoPresenters.toEventoCorporativoResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<List<EventoCorporativoResponseDto>> _listarEventosCorporativosAtivo(Long idAtivo) {
        List<EventoCorporativoResponseDto> responseDtos = consultaTodosEventosCorporativosUseCase.consultaTodosEventosCorporativos()
                .stream()
                .filter(domain -> domain.getAtivoVariavelDomain() != null)
                .filter(domain -> Objects.equals(domain.getAtivoVariavelDomain().getId(), idAtivo))
                .map(EventoCorporativoPresenters::toEventoCorporativoResponseDto)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    @Override
    public ResponseEntity<Void> _removerEventoCorporativo(Long idEventoCorporativo) {
        deletaEventoCorporativoUseCase.deletaEventoCorporativo(idEventoCorporativo);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
