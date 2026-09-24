package com.quantia.entrypoint.controllers;

import com.tracker.deepValueDomain.CarteiraApi;
import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.quantia.application.usecase.carteira.CadastraCarteiraUseCase;
import com.quantia.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.quantia.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.quantia.application.usecase.carteira.EncerraCarteiraUseCase;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.entrypoint.controllers.presenters.CarteiraPresenters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class CarteiraController implements CarteiraApi {

    private final CadastraCarteiraUseCase cadastraCarteiraUseCase;
    private final ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase;
    private final ConsultaCarteiraUseCase consultaCarteiraUseCase;
    private final EncerraCarteiraUseCase encerraCarteiraUseCase;

    public CarteiraController(CadastraCarteiraUseCase cadastraCarteiraUseCase,
                              ConsultaAllCarteirasUseCase consultaAllCarteirasUseCase,
                              ConsultaCarteiraUseCase consultaCarteiraUseCase,
                              EncerraCarteiraUseCase encerraCarteiraUseCase) {
        this.cadastraCarteiraUseCase = cadastraCarteiraUseCase;
        this.consultaAllCarteirasUseCase = consultaAllCarteirasUseCase;
        this.consultaCarteiraUseCase = consultaCarteiraUseCase;
        this.encerraCarteiraUseCase = encerraCarteiraUseCase;
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> _cadastraCarteira(CarteiraRequestDto carteiraRequestDto) {
        CarteiraDomain requestDomain = CarteiraPresenters.toCarteiraDomain(carteiraRequestDto);
        CarteiraDomain domain = cadastraCarteiraUseCase.cadastraCarteira(requestDomain);
        CarteiraResponseDto responseDto = CarteiraPresenters.toCarteiraResponseDto(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> _consultarCarteiraPorId(Long idCarteira) {
        CarteiraDomain domain = consultaCarteiraUseCase.consultaCarteira(idCarteira);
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
        List<CarteiraResponseDto> domains = consultaAllCarteirasUseCase.consultaAllCarteriras().stream()
                .map(CarteiraPresenters::toCarteiraResponseDto).toList();
        return ResponseEntity.ok(domains);
    }
}
