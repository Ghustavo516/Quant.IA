package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.CarteiraApi;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepValueDomain.gen.model.CriarCarteiraRequestDto;
import com.tracker.deepvalue.application.usecase.carteira.AtualizaCarteiraUseCase;
import com.tracker.deepvalue.application.usecase.carteira.CadastraCarteiraUseCase;
import com.tracker.deepvalue.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.tracker.deepvalue.application.usecase.carteira.DeletaCarteiraUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class CarteiraController implements CarteiraApi {

    private final CadastraCarteiraUseCase cadastraCarteiraUseCase;
    private final ConsultaCarteiraUseCase consultaCarteiraUseCase;
    private final AtualizaCarteiraUseCase atualizaCarteiraUseCase;
    private final DeletaCarteiraUseCase deletaCarteiraUseCase;

    public CarteiraController(CadastraCarteiraUseCase cadastraCarteiraUseCase,
                              ConsultaCarteiraUseCase consultaCarteiraUseCase,
                              AtualizaCarteiraUseCase atualizaCarteiraUseCase,
                              DeletaCarteiraUseCase deletaCarteiraUseCase) {
        this.cadastraCarteiraUseCase = cadastraCarteiraUseCase;
        this.consultaCarteiraUseCase = consultaCarteiraUseCase;
        this.atualizaCarteiraUseCase = atualizaCarteiraUseCase;
        this.deletaCarteiraUseCase = deletaCarteiraUseCase;
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> _consultarCarteiraPorId(Long idCarteira) {
        return null;
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> _criarCarteira(CriarCarteiraRequestDto criarCarteiraRequestDto) {
        return null;
    }

    @Override
    public ResponseEntity<Void> _encerrarCarteira(Long idCarteira) {
        return null;
    }

    @Override
    public ResponseEntity<List<CarteiraResponseDto>> _listarCarteiras() {
        return null;
    }
}
