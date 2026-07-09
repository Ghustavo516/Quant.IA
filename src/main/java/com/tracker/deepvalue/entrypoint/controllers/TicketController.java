package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.AtivoApi;
import com.tracker.deepValueDomain.gen.model.AtivoResponseDto;
import com.tracker.deepValueDomain.gen.model.CriarAtivoRequestDto;
import com.tracker.deepValueDomain.gen.model.HistoricoPrecoResponseDto;
import com.tracker.deepvalue.application.usecase.carteira.AtualizaCarteiraUseCase;
import com.tracker.deepvalue.application.usecase.ticket.AtualizaTicketUseCase;
import com.tracker.deepvalue.application.usecase.ticket.CadastraTicketUseCase;
import com.tracker.deepvalue.application.usecase.ticket.ConsultaTicketUseCase;
import com.tracker.deepvalue.application.usecase.ticket.DeletaTicketUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class TicketController implements AtivoApi {

    private final CadastraTicketUseCase cadastraTicketUseCase;
    private final ConsultaTicketUseCase consultaTicketUseCase;
    private final AtualizaTicketUseCase atualizaTicketUseCase;
    private final DeletaTicketUseCase deletaTicketUseCase;


    public TicketController(CadastraTicketUseCase cadastraTicketUseCase,
                            ConsultaTicketUseCase consultaTicketUseCase,
                            AtualizaTicketUseCase atualizaTicketUseCase,
                            DeletaTicketUseCase deletaTicketUseCase) {
        this.cadastraTicketUseCase = cadastraTicketUseCase;
        this.consultaTicketUseCase = consultaTicketUseCase;
        this.atualizaTicketUseCase = atualizaTicketUseCase;
        this.deletaTicketUseCase = deletaTicketUseCase;
    }

    @Override
    public ResponseEntity<AtivoResponseDto> _cadastrarAtivo(CriarAtivoRequestDto criarAtivoRequestDto) {
        return null;
    }

    @Override
    public ResponseEntity<AtivoResponseDto> _consultarAtivoPorId(Long idAtivo) {
        return null;
    }

    @Override
    public ResponseEntity<List<HistoricoPrecoResponseDto>> _consultarHistoricoPreco(Long idAtivo, OffsetDateTime dataInicio, OffsetDateTime dataFim) {
        return null;
    }

    @Override
    public ResponseEntity<List<AtivoResponseDto>> _listarAtivos(String nome) {
        return null;
    }
}
