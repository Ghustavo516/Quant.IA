//package com.tracker.deepvalue.entrypoint.controllers;
//
//import com.tracker.deepValueDomain.TicketApi;
//import com.tracker.deepValueDomain.gen.model.TicketResponseDto;
//import com.tracker.deepValueDomain.gen.model.TicketResumoResponseDto;
//import com.tracker.deepvalue.application.usecase.ativo.*;
//import com.tracker.deepvalue.domain.model.AtivoDomain;
//import com.tracker.deepvalue.entrypoint.controllers.presenters.AtivoPresenters;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//
//@Slf4j
//@RestController
//@RequestMapping("/v1")
//public class AtivoController implements TicketApi {
//
//    private final ConsultaAtivoUseCase consultaAtivoUseCase;
//    private final ConsultaAllAtivoUseCase consultaAllAtivoUseCase;
//    private final DeletaAtivoUseCase deletaAtivoUseCase;
//
//    public AtivoController(ConsultaAtivoUseCase consultaAtivoUseCase,
//                           ConsultaAllAtivoUseCase consultaAllAtivoUseCase,
//                           DeletaAtivoUseCase deletaAtivoUseCase) {
//        this.consultaAtivoUseCase = consultaAtivoUseCase;
//        this.consultaAllAtivoUseCase = consultaAllAtivoUseCase;
//        this.deletaAtivoUseCase = deletaAtivoUseCase;
//    }
//
////    @Override
////    public ResponseEntity<TicketResponseDto> _cadastrarAtivo(TicketRequestDto ticketRequestDto) {
////        AtivoDomain domain = TicketPresenters.toTicketDomain(ticketRequestDto);
////        cadastraTicketUseCase.cadastraTicket(domain);
////        return ResponseEntity.status(HttpStatus.CREATED).build();
////    }
//
//    @Override
//    public ResponseEntity<TicketResumoResponseDto> _consultarAtivoPorId(Long idTicket) {
//        AtivoDomain domain = consultaAtivoUseCase.consultaAtivo(idTicket);
//        TicketResumoResponseDto response = AtivoPresenters.toTicketResumoResponseDto(domain);
//        return ResponseEntity.ok(response);
//    }
//
//    @Override
//    public ResponseEntity<List<TicketResponseDto>> _listarAtivos() {
//        List<AtivoDomain> tickets = consultaAllAtivoUseCase.consultaAllAtivos();
//        List<TicketResponseDto> listResponseDto = AtivoPresenters.toListTicketResponseDto(tickets);
//        return ResponseEntity.ok(listResponseDto);
//    }
//
////    @Override
////    public ResponseEntity<Void> _updateTickets(Long idAtivo, TicketRequestDto ticketRequestDto) {
////        atualizaTicketUseCase.atualizaTicket(idAtivo, ticketRequestDto.getNome());
////        return ResponseEntity.status(HttpStatus.OK).build();
////    }
//
//    @Override
//    public ResponseEntity<Void> _deleteTickets(Long idAtivo) {
//        deletaAtivoUseCase.deletaTicket(idAtivo);
//        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
//    }
//
////    @Override
////    public ResponseEntity<List<HistoricoPrecoResponseDto>> _consultarHistoricoPreco(Long idAtivo,
////                                                                                    OffsetDateTime dataInicio,
////                                                                                    OffsetDateTime dataFim) {
////        LocalDateTime inicio = dataInicio != null ? dataInicio.toLocalDateTime() : null;
////        LocalDateTime fim = dataFim != null ? dataFim.toLocalDateTime() : null;
////        List<HistoricoPrecoDomain> historicos = consultaHistoricoUseCase.consultaPorTicket(idAtivo, inicio, fim);
////        return ResponseEntity.ok(HistoricoPrecoPresenters.toListHistoricoPrecoResponseDto(historicos));
////    }
//}
