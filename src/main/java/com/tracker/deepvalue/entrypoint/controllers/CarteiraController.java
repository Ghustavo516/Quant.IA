package com.tracker.deepvalue.entrypoint.controllers;

import com.tracker.deepValueDomain.CarteiraApi;
import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepvalue.application.usecase.carteira.*;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.entrypoint.controllers.presenters.CarteiraPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class CarteiraController implements CarteiraApi {

    //todo: remover as implementacao de atualizar carteira do projeto

    private final CadastraCarteiraUseCase cadastraCarteiraUseCase;
    private final ConsultaCarteiraUseCase consultaCarteiraUseCase;
    private final ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase;
    private final EncerraCarteiraUseCase encerraCarteiraUseCase;

    public CarteiraController(CadastraCarteiraUseCase cadastraCarteiraUseCase,
                              ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase,
                              ConsultaCarteiraUseCase consultaCarteiraUseCase,
                              AtualizaCarteiraUseCase atualizaCarteiraUseCase,
                              EncerraCarteiraUseCase encerraCarteiraUseCase) {
        this.cadastraCarteiraUseCase = cadastraCarteiraUseCase;
        this.consultaCarteiraUseCase = consultaCarteiraUseCase;
        this.consultaAllCarteirasUseCase = consultaAllCarteirasUseCase;
        this.encerraCarteiraUseCase = encerraCarteiraUseCase;
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> _cadastraCarteira(CarteiraRequestDto carteiraRequestDto) {
        CarteiraDomain domain = CarteiraPresenters.toCarteiraDomain(carteiraRequestDto);
        cadastraCarteiraUseCase.cadastraCarteira(domain);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> _consultarCarteiraPorId(Long idCarteira) {
        CarteiraDomain domain = consultaCarteiraUseCase.consultaCarteiraPorId(idCarteira);
        CarteiraResponseDto responseDto = CarteiraPresenters.toCarteiraResponseDto(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<Void> _encerrarCarteira(Long idCarteira) {
        encerraCarteiraUseCase.encerraCarteira(idCarteira);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Override
    public ResponseEntity<List<CarteiraResponseDto>> _listarCarteiras() {
        List<CarteiraDomain> domainList = consultaAllCarteirasUseCase.consultaAllCarteriras();
        List<CarteiraResponseDto> responseDtoList = CarteiraPresenters.toCarteiraResponseDtoList(domainList);
        return ResponseEntity.ok(responseDtoList);
    }
}
