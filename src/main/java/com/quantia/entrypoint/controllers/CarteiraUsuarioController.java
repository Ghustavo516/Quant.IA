package com.quantia.entrypoint.controllers;

import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.entrypoint.controllers.mappers.CarteiraDtoMapper;
import com.quantia.generated.api.CarteiraApi;
import com.quantia.generated.model.CarteiraResponseDto;
import com.quantia.generated.model.CriarCarteiraRequestDto;
import com.quantia.generated.model.LancamentoRequestDto;
import com.quantia.generated.model.LancamentoResponseDto;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@ConditionalOnProperty(name = "quantia.api.enabled", havingValue = "true")
public class CarteiraUsuarioController implements CarteiraApi {

    private final CarteiraUsuarioUseCase useCase;

    private final UsuarioTelegramUseCase usuarios;

    private final CarteiraDtoMapper mapper;

    public CarteiraUsuarioController(CarteiraUsuarioUseCase useCase,
                                     UsuarioTelegramUseCase usuarios,
                                     CarteiraDtoMapper mapper) {
        this.useCase = useCase;
        this.usuarios = usuarios;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<List<CarteiraResponseDto>> listarCarteiras(Long telegramId) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        List<CarteiraDomain> carteiraList = useCase.listar(idUsuario);
        List<CarteiraResponseDto> response = mapper.toCarteiras(carteiraList);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> buscarCarteira(Long id, Long telegramId) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        CarteiraDomain carteira = useCase.buscar(idUsuario, id);
        CarteiraResponseDto response = mapper.toResponse(carteira);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> criarCarteira(Long telegramId, CriarCarteiraRequestDto request) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        CarteiraDomain carteira = useCase.criar(idUsuario, request.getNome());
        CarteiraResponseDto response = mapper.toResponse(carteira);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<CarteiraResponseDto> renomearCarteira(Long id, Long telegramId,
                                                                CriarCarteiraRequestDto request) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        CarteiraDomain carteira = useCase.renomear(idUsuario, id, request.getNome());
        CarteiraResponseDto response = mapper.toResponse(carteira);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> excluirCarteira(Long id, Long telegramId) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        useCase.excluir(idUsuario, id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<LancamentoResponseDto>> listarLancamentos(Long id, Long telegramId, String ticket,
                                                                         Integer pagina, Integer tamanho) {
        Long usuarioId = usuarios.buscarIdPorTelegram(telegramId);
        var lancamentos = useCase.listarLancamentos(usuarioId, id, ticket, pagina, tamanho);
        return ResponseEntity.ok(mapper.toLancamentos(lancamentos));
    }

    @Override
    public ResponseEntity<Void> registrarLancamento(Long id, Long telegramId, LancamentoRequestDto request) {
        Long idUsuario = usuarios.buscarIdPorTelegram(telegramId);
        TipoOperacaoEnum tipo = mapper.toTipoOperacao(request.getTipo());
        LocalDateTime data = mapper.toData(request.getData());
        useCase.registrarLancamento(idUsuario, id, request.getTicket(), tipo, request.getQuantidade(),
            request.getPrecoUnitario(), data);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
