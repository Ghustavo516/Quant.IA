package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.EventoCorporativoApi;
import com.tracker.deepValueDomain.gen.model.EventoCorporativoRequestDto;
import com.tracker.deepValueDomain.gen.model.EventoCorporativoResponseDto;
import com.tracker.deepvalue.application.usecase.eventoCorporativo.AtualizaEventoCorporativoUseCase;
import com.tracker.deepvalue.application.usecase.eventoCorporativo.CadastroEventoCorporativoUseCase;
import com.tracker.deepvalue.application.usecase.eventoCorporativo.ConsultaEventoCorporativoUseCase;
import com.tracker.deepvalue.application.usecase.eventoCorporativo.ConsultaTodosEventosCorporativosUseCase;
import com.tracker.deepvalue.application.usecase.eventoCorporativo.DeletaEventoCorporativoUseCase;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.EventoCorporativoPresenters;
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
        EventoCorporativoDomain domain = EventoCorporativoPresenters.toEventoCorporativoDomain(eventoCorporativoRequestDto);
        domain.setId(idEventoCorporativo);

        EventoCorporativoDomain domainUpdated = atualizaEventoCorporativoUseCase.atualizaEventoCorporativo(domain);
        return ResponseEntity.ok(EventoCorporativoPresenters.toEventoCorporativoResponseDto(domainUpdated));
    }

    @Override
    public ResponseEntity<EventoCorporativoResponseDto> _cadastrarEventoCorporativoAtivo(Long idAtivo,
                                                                                         EventoCorporativoRequestDto eventoCorporativoRequestDto) {
        EventoCorporativoDomain domain = EventoCorporativoPresenters.toEventoCorporativoDomain(eventoCorporativoRequestDto);
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setId(idAtivo);
        domain.setAtivoVariavelDomain(ativo);

        EventoCorporativoDomain domainCreated = cadastroEventoCorporativoUseCase.cadastraEventoCorporativo(domain);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EventoCorporativoPresenters.toEventoCorporativoResponseDto(domainCreated));
    }

    @Override
    public ResponseEntity<EventoCorporativoResponseDto> _consultarEventoCorporativoPorId(Long idEventoCorporativo) {
        EventoCorporativoDomain domain = consultaEventoCorporativoUseCase.consultaEventoCorporativo(idEventoCorporativo);
        return ResponseEntity.ok(EventoCorporativoPresenters.toEventoCorporativoResponseDto(domain));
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
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
