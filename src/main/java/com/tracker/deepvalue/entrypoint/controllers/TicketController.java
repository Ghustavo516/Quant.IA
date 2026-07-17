package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.TicketApi;
import com.tracker.deepValueDomain.gen.model.HistoricoPrecoResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketRequestDto;
import com.tracker.deepValueDomain.gen.model.TicketResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketResumoResponseDto;
import com.tracker.deepvalue.application.usecase.ticket.*;
import com.tracker.deepvalue.domain.model.TicketDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.TicketPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class TicketController implements TicketApi {

    private final CadastraTicketUseCase cadastraTicketUseCase;
    private final ConsultaTicketUseCase consultaTicketUseCase;
    private final ConsultaAllTicketsUseCase consultaAllTicketsUseCase;
    private final AtualizaTicketUseCase atualizaTicketUseCase;
    private final DeletaTicketUseCase deletaTicketUseCase;


    public TicketController(CadastraTicketUseCase cadastraTicketUseCase,
                            ConsultaTicketUseCase consultaTicketUseCase,
                            ConsultaAllTicketsUseCase consultaAllTicketsUseCase,
                            AtualizaTicketUseCase atualizaTicketUseCase,
                            DeletaTicketUseCase deletaTicketUseCase) {
        this.cadastraTicketUseCase = cadastraTicketUseCase;
        this.consultaTicketUseCase = consultaTicketUseCase;
        this.consultaAllTicketsUseCase = consultaAllTicketsUseCase;
        this.atualizaTicketUseCase = atualizaTicketUseCase;
        this.deletaTicketUseCase = deletaTicketUseCase;
    }

    @Override
    public ResponseEntity<TicketResponseDto> _cadastrarAtivo(TicketRequestDto ticketRequestDto) {
        TicketDomain domain = TicketPresenters.toTicketDomain(ticketRequestDto);
        cadastraTicketUseCase.cadastraTicket(domain);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<TicketResumoResponseDto> _consultarAtivoPorId(Long idTicket) {
        TicketDomain domain = consultaTicketUseCase.consultaPorId(idTicket);
        TicketResumoResponseDto response = TicketPresenters.toTicketResumoResponseDto(domain);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<TicketResponseDto>> _listarAtivos() {
        List<TicketDomain> tickets = consultaAllTicketsUseCase.consusltaAllTickets();
        List<TicketResponseDto> listResponseDto = TicketPresenters.toListTicketResponseDto(tickets);
        return ResponseEntity.ok(listResponseDto);
    }

    @Override
    public ResponseEntity<Void> _updateTickets(Long idAtivo, TicketRequestDto ticketRequestDto) {
        atualizaTicketUseCase.atualizaTicket(idAtivo, ticketRequestDto.getNome());
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Override
    public ResponseEntity<Void> _deleteTickets(Long idAtivo) {
        deletaTicketUseCase.deletaTicket(idAtivo);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
